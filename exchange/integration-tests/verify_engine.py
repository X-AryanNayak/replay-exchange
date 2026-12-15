"""Verifies the real engine and Java services through IPC; no FIX gateway is simulated."""

import base64
import http.client
import json
import os
from pathlib import Path
import socket
import struct
import subprocess
import time
import sys
from datetime import datetime, timedelta

IS_AUTOMATIC = "--automatic" in sys.argv
ROOT = Path(__file__).resolve().parent.parent
RUNTIME = ROOT / ".verification"
RUNTIME.mkdir(exist_ok=True)
PROCESSES = []
LOGS = []


def launch(name, command):
    """Start one owned process and retain its log for cleanup.

    Args:
        name: Log filename stem.
        command: Executable and argument list, passed without a shell.
    Returns:
        The child process used for readiness and exit checks.
    Raises:
        OSError: The executable or log cannot be opened."""
    log = (RUNTIME / (name + ".log")).open("w")
    LOGS.append(log)
    process = subprocess.Popen(
        command,
        cwd=ROOT,
        stdout=log,
        stderr=subprocess.STDOUT,
        creationflags=subprocess.CREATE_NO_WINDOW,
    )
    PROCESSES.append(process)
    return process


def request(port, path, body=None, method=None, headers=None):
    """Send one local HTTP request and read its complete response.

    Args:
        port: Service listener port.
        path: API path including any query parameters.
        body: Optional JSON dictionary, text or binary request body.
        method: Explicit method; otherwise infer POST or GET.
        headers: Additional HTTP headers for non-JSON bodies.
    Returns:
        A pair containing HTTP status and raw response bytes.
    Raises:
        OSError: Connection or request timeout failure."""
    connection = http.client.HTTPConnection("127.0.0.1", port, timeout=15)
    if isinstance(body, dict):
        body = json.dumps(body)
        headers = {"Content-Type": "application/json"}
    connection.request(
        method or ("POST" if body is not None else "GET"), path, body, headers or {}
    )
    response = connection.getresponse()
    data = response.read()
    connection.close()
    return response.status, data


def wait_for(port, path, predicate=lambda data: True, timeout=30):
    """Poll readiness with a bounded deadline, allowing transient startup failures.

    Args:
        port: Service listener port.
        path: JSON endpoint to poll.
        predicate: Required condition on a successful JSON response.
        timeout: Maximum polling duration in seconds, excluding request latency.
    Returns:
        The first successful JSON response satisfying the predicate.
    Raises:
        AssertionError: The expected state never becomes observable."""
    for attempt in range(timeout * 4):
        try:
            status, raw = request(port, path)
            data = json.loads(raw)
            if status == 200 and predicate(data):
                return data
        except (OSError, ValueError):
            pass
        time.sleep(0.25)
    raise AssertionError("Timed out: " + path)


def websocket_snapshot():
    """Upgrade a socket, subscribe to TCS and require depth plus a real candle.

    The client masks outbound frames and decodes complete server frame payloads.
    Returns:
        None after validating the first useful subscription snapshot.
    Raises:
        AssertionError: The handshake or snapshot is incomplete.
        OSError: The local service closes or times out."""
    connection = socket.create_connection(("127.0.0.1", 18081), timeout=5)
    key = base64.b64encode(os.urandom(16)).decode()
    connection.sendall(
        (
            "GET /ws/market HTTP/1.1\r\nHost: localhost:18081\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Version: 13\r\nSec-WebSocket-Key: "
            + key
            + "\r\n\r\n"
        ).encode()
    )
    headers = b""
    while not headers.endswith(b"\r\n\r\n"):
        chunk = connection.recv(1)
        if not chunk:
            raise AssertionError("Socket closed during upgrade")
        headers += chunk
    assert b"101" in headers, headers
    payload = b'{"action":"subscribe","symbols":["TCS"]}'
    mask = os.urandom(4)
    connection.sendall(
        bytes([0x81, 0x80 | len(payload)])
        + mask
        + bytes(value ^ mask[index % 4] for index, value in enumerate(payload))
    )

    def read_exact(length):
        """Read a complete frame field or fail if the socket closes early."""
        result = b""
        while len(result) < length:
            chunk = connection.recv(length - len(result))
            if not chunk:
                raise AssertionError("Socket closed")
            result += chunk
        return result

    for _ in range(10):
        header = read_exact(2)
        length = header[1] & 127
        if length == 126:
            length = struct.unpack("!H", read_exact(2))[0]
        if length == 127:
            length = struct.unpack("!Q", read_exact(8))[0]
        data = json.loads(read_exact(length))
        if data.get("t") == "snapshot":
            assert any(message["t"] == "depth" for message in data["messages"]), data
            assert any(message["t"] == "candle" for message in data["messages"]), data
            connection.close()
            return
    raise AssertionError("No snapshot")


try:
    shm = str(RUNTIME / ("shm-" + str(int(time.time()))))
    common_args = [
        "java",
        "--add-opens",
        "java.base/jdk.internal.misc=ALL-UNNAMED",
        "-jar",
    ]
    launch(
        "control",
        common_args
        + [
            str(ROOT / "system-control/target/system-control-0.1.0-SNAPSHOT.jar"),
            "--server.port=18080",
            *([] if IS_AUTOMATIC else ["--spring.profiles.active=test-mode"]),
            "--replay-exchange.shm-dir=" + shm,
            "--replay-exchange.export-dir=" + str(RUNTIME / "exports"),
        ],
    )
    wait_for(18080, "/api/run/status")
    launch(
        "market",
        common_args
        + [
            str(ROOT / "market-data/target/market-data-0.1.0-SNAPSHOT.jar"),
            "--server.port=18081",
            "--replay-exchange.shm-dir=" + shm,
        ],
    )
    wait_for(18081, "/api/fix/status")
    status, raw = request(18081, "/api/fix/sessions")
    assert status == 200 and len(json.loads(raw)) == 4, raw
    boundary = "Replay ExchangeSmoke"
    # Upload a complete source day, then select the one-minute scenario window below.
    source_open = datetime.fromisoformat("2026-11-30T09:15:00")
    csv = "timestamp,open,high,low,close,volume\n" + "".join(
        f"{source_open + timedelta(minutes=minute)},100,101,99,100,50\n"
        for minute in range(375)
    )
    body = (
        "--"
        + boundary
        + '\r\nContent-Disposition: form-data; name="file"; filename="TCS.csv"\r\nContent-Type: text/csv\r\n\r\n'
        + csv
        + "\r\n--"
        + boundary
        + "--\r\n"
    ).encode()
    status, raw = request(
        18080,
        "/api/setup/csv?intervalMinutes=1",
        body,
        "POST",
        {"Content-Type": "multipart/form-data; boundary=" + boundary},
    )
    assert status == 200, raw
    upload = json.loads(raw)
    assert not upload["errors"], upload
    start = int(datetime.fromisoformat("2026-11-30T09:15:00+05:30").timestamp() * 1000)
    setup = {
        "instruments": [
            {
                "instrument": upload["instrument"],
                "source": "CSV",
                "reference": upload["uploadId"],
            }
        ],
        "day": "2026-11-30",
        "intervalMinutes": 1,
        "windowStart": start,
        "windowEnd": start + 60000,
        "preset": "Normal",
        "seed": 42,
    }
    status, raw = request(18080, "/api/setup/validate", setup)
    assert status == 200 and not json.loads(raw)["errors"], raw
    status, raw = request(18080, "/api/setup/start", setup)
    assert status == 409, raw
    classpath = (
        str(ROOT / "common/target/classes")
        + ";"
        + str(Path.home() / ".m2/repository/org/agrona/agrona/2.5.0/agrona-2.5.0.jar")
    )
    launch(
        "engine",
        common_args
        + [
            str(ROOT / "matching-engine/target/matching-engine-0.1.0-SNAPSHOT.jar"),
            "--shm-dir=" + shm,
            "--inspection-port=18082",
            "--live-capacity=256",
            "--history-capacity=10000",
            "--warmup-orders=1000",
        ],
    )
    wait_for(18080, "/api/run/status", lambda data: data["engineReady"])
    status, raw = request(18080, "/api/setup/start", setup)
    assert status == 200, raw
    wait_for(18080, "/api/run/status", lambda data: data["state"] == "RUNNING")
    if not IS_AUTOMATIC:
        probe = launch(
            "probe",
            [
                "java",
                "--add-opens",
                "java.base/jdk.internal.misc=ALL-UNNAMED",
                "-cp",
                classpath,
                str(ROOT / "integration-tests/EngineOrderProbe.java"),
                shm,
            ],
        )
        assert probe.wait(timeout=20) == 0
        order = wait_for(
            18081, "/api/fix/search?q=SMOKE-1", lambda data: len(data) == 1
        )[0]
        assert (
            order["state"]["cumQty"] == 10
            and order["state"]["leavesQty"] == 0
            and order["state"]["ordStatus"] == ord("4")
        ), order
        fok = wait_for(18081, "/api/fix/search?q=PROBE-3", lambda data: len(data) == 1)[
            0
        ]
        assert fok["state"]["cumQty"] == 0 and fok["state"]["ordStatus"] == ord("4"), (
            fok
        )
        filled = wait_for(
            18081, "/api/fix/search?q=PROBE-4", lambda data: len(data) == 1
        )[0]
        assert filled["state"]["cumQty"] == 10 and filled["state"]["ordStatus"] == ord(
            "2"
        ), filled
        websocket_snapshot()
        status, raw = request(18080, "/api/control/freeze", method="POST")
        assert status == 200 and json.loads(raw)["state"] == "FROZEN", raw
        request(18080, "/api/control/unfreeze", method="POST")
        status, raw = request(18080, "/api/control/step?ticks=600", method="POST")
        assert status == 200, raw
    ended = wait_for(
        18080,
        "/api/run/status",
        lambda data: data["state"] == "ENDED" and data["finalExport"],
        timeout=100,
    )
    if IS_AUTOMATIC:
        websocket_snapshot()
    assert Path(ended["finalExport"]).is_file()
    status, raw = request(18080, "/api/export.xlsx")
    assert status == 200 and raw.startswith(b"PK"), raw[:100]
    status, raw = request(18080, "/api/setup/reset", method="POST")
    assert status == 200, raw
    wait_for(18080, "/api/run/status", lambda data: data["state"] == "IDLE")
    wait_for(18081, "/api/fix/search?q=SMOKE-1", lambda data: len(data) == 0)
    print(
        "PASS: automatic system traders, anchor checkpoints and end-of-day"
        if IS_AUTOMATIC
        else "PASS: REAL engine IOC partial fill, FOK cancellation/full fill, startup handshakes, FIX history, market WebSocket, clock freeze/resume, final export and coordinated reset"
    )
finally:
    for process in reversed(PROCESSES):
        process.terminate()
        try:
            process.wait(timeout=10)
        except subprocess.TimeoutExpired:
            process.kill()
            process.wait()
    for log in LOGS:
        log.close()
