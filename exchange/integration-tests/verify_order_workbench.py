"""Exercise real FIX clients, gateway, matching engine and evidence evaluators in an isolated run.

The controlled clock prevents system traders from changing scenario liquidity. Each order declares
its expected reports before submission; all services are stopped even when an assertion fails.
"""

import json
from pathlib import Path
import shutil
import subprocess
import time
from urllib.request import Request, urlopen
from datetime import datetime, timedelta, timezone
import uuid

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / ".verification" / ("wire-" + uuid.uuid4().hex)
RUNTIME.mkdir(parents=True)
PROCESSES = []
LOGS = []


def request(port, path, body=None, headers=None):
    """Send JSON or multipart data to an owned local service and decode its response."""
    if isinstance(body, dict):
        body = json.dumps(body).encode()
        headers = {"Content-Type": "application/json"}
    with urlopen(
        Request(f"http://127.0.0.1:{port}{path}", body, headers or {}), timeout=15
    ) as response:
        return json.load(response)


def wait(port, path, predicate=lambda value: True):
    """Allow startup latency, but fail if readiness is not achieved within one minute."""
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline:
        if any(process.poll() is not None for process in PROCESSES):
            raise AssertionError(f"Service exited; inspect {RUNTIME}")
        try:
            value = request(port, path)
            if predicate(value):
                return value
        except (OSError, ValueError):
            pass
        time.sleep(0.1)
    raise AssertionError(f"Timed out: {path}; logs: {RUNTIME}")


def launch(module, port, *arguments):
    """Start an isolated Java service with explicit config, IPC and log locations."""
    classifier = "-app" if module in ("order-gateway", "order-verification") else ""
    log = (RUNTIME / f"{module}.log").open("w", encoding="utf-8")
    LOGS.append(log)
    command = [
        "java",
        "--add-opens",
        "java.base/jdk.internal.misc=ALL-UNNAMED",
        "-jar",
        str(
            ROOT.parent
            / "trading/order-service/target/order-service-0.1.0-SNAPSHOT-app.jar"
            if module == "order-verification"
            else ROOT / module / "target" / f"{module}-0.1.0-SNAPSHOT{classifier}.jar"
        ),
        f"--server.port={port}",
        f"--replay-exchange.config-dir={RUNTIME / 'config'}",
        f"--replay-exchange.shm-dir={RUNTIME / 'shm'}",
        *arguments,
    ]
    PROCESSES.append(
        subprocess.Popen(
            command,
            cwd=ROOT,
            stdout=log,
            stderr=subprocess.STDOUT,
            creationflags=subprocess.CREATE_NO_WINDOW,
        )
    )


def submit(session, name, tags, expected, location, quantity=25, cumulative=0):
    """Declare a result, send its blocks over FIX, and require both report and engine evidence to pass."""
    now = datetime.now(timezone.utc).strftime("%Y%m%d-%H:%M:%S.%f")[:-3]
    fields = {
        35: "D",
        11: name,
        55: "TCS",
        54: "1",
        38: str(quantity),
        40: "2",
        44: "100",
        59: "0",
        60: now,
    }
    if session == "Re":
        fields[21] = "1"
    fields.update(tags)
    for tag in [tag for tag, value in fields.items() if value is None]:
        del fields[tag]
    order = request(
        19083,
        "/api/verification/orders",
        {
            "session": session,
            "tags": fields,
            "expectedTags": expected,
            "absentTags": [],
            "quantity": quantity,
            "initialCumulative": cumulative,
            "isFillOrKill": fields.get(59) == "4",
            "expectedLocation": location,
        },
    )
    result = wait(
        19083,
        "/api/verification",
        lambda state: any(
            item["id"] == order["id"] and item["status"] != "WAITING"
            for item in state["orders"]
        ),
    )
    actual = next(item for item in result["orders"] if item["id"] == order["id"])
    assert actual["status"] == "PASS", (name, actual)
    return actual


try:
    shutil.copytree(ROOT / "config", RUNTIME / "config")
    sessions = RUNTIME / "config/fix-sessions.yml"
    sessions.write_text(
        sessions.read_text(encoding="utf-8").replace("9876", "19876"), encoding="utf-8"
    )
    launch(
        "system-control",
        19080,
        "--spring.profiles.active=test-mode",
        f"--replay-exchange.export-dir={RUNTIME / 'exports'}",
    )
    wait(19080, "/api/run/status")
    launch("market-data", 19081)
    wait(19081, "/api/fix/status")
    launch(
        "matching-engine",
        0,
        f"--config-dir={RUNTIME / 'config'}",
        f"--shm-dir={RUNTIME / 'shm'}",
        "--inspection-port=19082",
        "--live-capacity=1024",
        "--history-capacity=10000",
        "--warmup-orders=10",
    )
    wait(19080, "/api/run/status", lambda state: state["engineReady"])
    launch(
        "order-gateway",
        19084,
        f"--replay-exchange.fix-store-dir={RUNTIME / 'gateway-store'}",
    )
    wait(19084, "/api/gateway/status")
    launch(
        "order-verification",
        19083,
        "--replay-exchange.inspection-url=http://127.0.0.1:19082",
        "--replay-exchange.control-url=http://127.0.0.1:19080",
        f"--replay-exchange.verification-store-dir={RUNTIME / 'client-store'}",
    )
    wait(
        19083,
        "/api/verification",
        lambda state: len(state["sessions"]) == 4 and all(state["sessions"].values()),
    )
    # Upload a complete source day, then select the one-minute scenario window below.
    source_open = datetime.fromisoformat("2026-11-30T09:15:00")
    csv = "timestamp,open,high,low,close,volume\n" + "".join(
        f"{source_open + timedelta(minutes=minute)},100,110,90,100,50\n"
        for minute in range(375)
    )
    boundary = "ReplayExchangeVerification"
    body = (
        f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="TCS.csv"\r\nContent-Type: text/csv\r\n\r\n{csv}\r\n--{boundary}--\r\n'
    ).encode()
    upload = request(
        19080,
        "/api/setup/csv?intervalMinutes=1",
        body,
        {"Content-Type": f"multipart/form-data; boundary={boundary}"},
    )
    assert not upload["errors"], upload
    start = int(datetime.fromisoformat("2026-11-30T09:15:00+05:30").timestamp() * 1000)
    request(
        19080,
        "/api/setup/start",
        {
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
            "windowEnd": start + 300000,
            "preset": "Normal",
            "seed": 42,
        },
    )
    wait(19080, "/api/run/status", lambda state: state["state"] == "RUNNING")
    for session in ("Sa", "Re"):
        prefix = session + "-"
        # A fresh reject must have an actual rejected report and no admitted engine record.
        for name, amendment in (
            ("negative", {38: "-1"}),
            ("zero", {38: "0"}),
            ("offtick", {44: "100.01"}),
            ("stop-ioc", {40: "3", 44: None, 99: "101", 59: "3"}),
        ):
            submit(
                session,
                prefix + name,
                amendment,
                {35: "8", 150: "8", 39: "8", 151: "0"},
                "REJECTED",
            )
        submit(
            session,
            prefix + "rest",
            {44: "99"},
            {35: "8", 150: "0", 39: "0", 14: "0", 151: "25"},
            "ACTIVE",
        )
        submit(
            session,
            prefix + "rest",
            {44: "98", 38: "30"},
            {35: "8", 150: "8", 39: "8", 38: "30", 44: "98", 151: "0"},
            "REJECTED",
            30,
        )
        submit(
            session,
            prefix + "replace",
            {35: "G", 41: prefix + "rest", 44: "99", 38: "20"},
            {
                35: "8",
                150: "5",
                39: "5" if session == "Re" else "0",
                14: "0",
                151: "20",
            },
            "ACTIVE",
            20,
        )
        submit(
            session,
            prefix + "obsolete",
            {35: "F", 41: prefix + "rest", 40: None, 44: None, 59: None, 21: None},
            {35: "9", 434: "1", 102: "1"},
            "UNCHANGED",
            20,
        )
        submit(
            session,
            prefix + "cancel",
            {35: "F", 41: prefix + "replace", 40: None, 44: None, 59: None, 21: None},
            {35: "8", 150: "4", 39: "4", 14: "0", 151: "0"},
            "TERMINAL",
            20,
        )
        for repetition in range(2):
            submit(
                session,
                prefix + "cancel",
                {35: "H", 38: None, 40: None, 44: None, 59: None, 21: None, 60: None},
                {
                    35: "8",
                    150: "0" if session == "Re" else "I",
                    39: "4",
                    14: "0",
                    151: "0",
                },
                "UNCHANGED",
                20,
            )
        for tif in ("3", "4"):
            for price_type in ("1", "2"):
                submit(
                    session,
                    prefix + tif + price_type,
                    {40: price_type, 44: None if price_type == "1" else "100", 59: tif},
                    {35: "8", 150: "4", 39: "4", 14: "0", 151: "0"},
                    "TERMINAL",
                )
    # Controlled opposite-account liquidity exercises real wire trades, partial IOC and FOK no-partial-fill.
    submit(
        "Re",
        "maker-partial",
        {54: "2", 38: "10"},
        {35: "8", 39: "0", 151: "10"},
        "ACTIVE",
        10,
    )
    submit(
        "Sa",
        "ioc-partial",
        {59: "3"},
        {35: "8", 39: "4", 14: "10", 151: "0"},
        "TERMINAL",
    )
    submit(
        "Sa",
        "maker-fok",
        {54: "2", 38: "25"},
        {35: "8", 39: "0", 151: "25"},
        "ACTIVE",
    )
    submit(
        "Re",
        "fok-full",
        {59: "4"},
        {35: "8", 39: "2", 14: "25", 151: "0"},
        "TERMINAL",
    )
    final = wait(
        19083,
        "/api/verification",
        lambda state: all(
            any(
                order["clientId"] == name
                and order.get("currentExchange", {}).get("current", {}).get("cumQty")
                == filled
                and not order["currentExchange"]["current"]["isActive"]
                for order in state["orders"]
            )
            for name, filled in (("maker-partial", 10), ("maker-fok", 25))
        ),
    )
    from trading_checks import verify_trading

    verify_trading(request, wait, start)
    final = request(19083, "/api/verification")
    assert final["failed"] == 0 and final["waiting"] == 0
    (RUNTIME / "evidence.json").write_text(
        json.dumps(final, indent=2), encoding="utf-8"
    )
    print(
        f"PASS: {final['passed']} real-wire order checkpoints; evidence: {RUNTIME / 'evidence.json'}"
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
