"""Start, stop and reset this checkout's local services without additional Python packages."""

from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import shutil
import socket
import subprocess
import sys
import time
import urllib.request
import webbrowser

ROOT = Path(__file__).resolve().parents[1]
EXCHANGE = ROOT / "exchange"
RUNTIME = ROOT / "runtime"
HIDDEN = subprocess.CREATE_NO_WINDOW if os.name == "nt" else 0
PORTS = (8001, 8080, 8081, 8083, 8084, 9876, 5173)


def process_inventory() -> list[dict]:
    """Read Windows process identity and command lines; this query does not change processes.

    Returns:
        Process IDs, names and command lines used to distinguish this checkout from other apps.
    Raises:
        RuntimeError: Windows cannot provide a process inventory.
    """
    command = (
        "Get-CimInstance Win32_Process | "
        "Select-Object ProcessId,Name,CommandLine,CreationDate | ConvertTo-Json -Compress"
    )
    result = subprocess.run(
        ["powershell.exe", "-NoProfile", "-Command", command],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        creationflags=HIDDEN,
        timeout=30,
        check=True,
    )
    data = json.loads(result.stdout or "[]")
    return data if isinstance(data, list) else [data]


def is_workspace_service(process: dict, root: Path = ROOT) -> bool:
    """Identify only Java, Python and Node service commands rooted in this checkout.

    Args:
        process: A fresh process-inventory entry.
        root: Checkout to stop; tests may supply an isolated fixture.
    Returns:
        Whether this is one of the simulator's service processes, not an unrelated runtime.
    """
    name = str(process.get("Name", "")).lower()
    command = str(process.get("CommandLine") or "").replace("\\", "/").lower()
    prefix = str(root.resolve()).replace("\\", "/").lower().rstrip("/") + "/"
    if name not in {"java.exe", "javaw.exe", "python.exe", "pythonw.exe", "node.exe"}:
        return False
    if int(process.get("ProcessId", 0)) == os.getpid():
        return False
    services = (
        "system-control",
        "market-data",
        "matching-engine",
        "order-gateway",
        "order-verification",
    )
    if name in {"java.exe", "javaw.exe"}:
        jars = prefix + "trading/order-service/target/order-service-" in command or any(
            prefix + f"exchange/{service}/target/{service}-" in command
            for service in services
        )
        main_classes = (
            "com.replayexchange.systemcontrol.systemcontrolapplication",
            "com.replayexchange.marketdata.marketdataapplication",
            "com.replayexchange.matchingengine.matchingengineapplication",
            "com.replayexchange.ordergateway.ordergatewayapplication",
            "com.replayexchange.verification.orderverificationapplication",
            "com.replayexchange.trading.tradingapplication",
        )
        return ("-jar" in command and jars) or (
            prefix in command and any(main in command for main in main_classes)
        )
    # Python's Windows launcher may be a parent of this process. Never select the controller itself.
    markers = ("exchange/yahoo-client/", "ui/node_modules/vite/")
    return any(prefix + marker in command for marker in markers)


SERVICES = {
    "yahoo": ("Yahoo Client", 8001),
    "system-control": ("System Control", 8080),
    "market-data": ("Market Data", 8081),
    "engine": ("Matching Engine", None),
    "order-gateway": ("Order Gateway", 8084),
    "order-verification": ("Order Service", 8083),
    "ui": ("User Interface", 5173),
}
DASHBOARDS = [
    "http://127.0.0.1:5173" + route
    for route in ("/exchange", "/fix-dashboard", "/order-dashboard", "/trace")
]


def service_key(item: dict) -> str:
    """Map a workspace process to its service identifier."""
    command = item["CommandLine"].lower().replace("-", "")
    if item["Name"].lower().startswith("python"):
        return "yahoo"
    if item["Name"].lower() == "node.exe":
        return "ui"
    for key in ("system-control", "market-data", "matching-engine", "order-gateway"):
        if key.replace("-", "") in command:
            return "engine" if key == "matching-engine" else key
    return "order-verification"


def report(key: str, pid: int | None, status: str) -> None:
    """Print the service name, process ID, port and current status."""
    label, port = SERVICES[key]
    print(f"{label:<22} PID {pid or '-':<7} PORT {port or '-':<5} {status}", flush=True)


def inventory() -> list[dict]:
    """Return only service processes that belong to this checkout."""
    return [item for item in process_inventory() if is_workspace_service(item)]


def stop(*, keep_ledger: bool = False) -> None:
    """Stop all services belonging to this checkout, including services from the old launcher.

    Step 1: Resolve command lines to the repository rather than killing by executable name or port.
    Step 2: Recheck process creation identity immediately before terminating each process tree.
    Step 3: Verify no matching service survives. Cleanup counts its own ledger removal.
    Raises:
        RuntimeError: Any owned service cannot be stopped.
    """
    matches = inventory()
    for item in matches:
        report(service_key(item), item["ProcessId"], "FOUND")
    present = {service_key(item) for item in matches}
    for key in SERVICES:
        if key not in present:
            report(key, None, "ALREADY STOPPED")
    for original in reversed(matches):
        pid = original["ProcessId"]
        key = service_key(original)
        current = next(
            (
                item
                for item in inventory()
                if item["ProcessId"] == pid
                and item.get("CreationDate") == original.get("CreationDate")
            ),
            None,
        )
        if not current:
            report(key, pid, "ALREADY STOPPED")
            continue
        try:
            result = subprocess.run(
                ["taskkill", "/PID", str(pid), "/T", "/F"],
                capture_output=True,
                text=True,
                creationflags=HIDDEN,
                timeout=20,
            )
            detail = result.stderr.strip()
        except (OSError, subprocess.TimeoutExpired) as error:
            detail = str(error)
        alive = any(
            item["ProcessId"] == pid
            and item.get("CreationDate") == original.get("CreationDate")
            for item in inventory()
        )
        report(key, pid, f"FAILED {detail}" if alive else "STOPPED")
    survivors = inventory()
    remaining = {item["ProcessId"] for item in survivors}
    stopped = sum(item["ProcessId"] not in remaining for item in matches)
    stopped_services = present - {service_key(item) for item in survivors}
    print(
        f"Stopped {len(stopped_services)} service(s) ({stopped} processes), {len(survivors)} failure(s)."
    )
    if survivors:
        raise RuntimeError("Some project services remain running. Retry stop.bat.")
    ledger = RUNTIME / "services.json"
    if not keep_ledger and ledger.exists() and RUNTIME.resolve() == RUNTIME.absolute():
        ledger.unlink()
        print("REMOVED", ledger)


def remove_generated(
    path: Path, root: Path = ROOT, totals: list[int] | None = None
) -> None:
    """Delete an explicitly selected generated path only after verifying checkout containment.

    Symlinks and junctions are refused so cleanup cannot traverse into another directory.
    Args:
        path: One known generated file or directory.
        root: Checkout boundary.
        totals: Shared count of removed files and their total size in bytes.
    Raises:
        ValueError: The path escapes the checkout or is a link/junction.
    """
    resolved_root = root.resolve()
    resolved = path.resolve()
    if resolved == resolved_root or not resolved.is_relative_to(resolved_root):
        raise ValueError(f"Cleanup target is outside the checkout: {path}")
    if path.is_symlink() or (hasattr(path, "is_junction") and path.is_junction()):
        raise ValueError(f"Cleanup does not follow links: {path}")
    if not path.exists():
        print("SKIPPED (absent)", path)
        return
    if totals is None:
        totals = [0, 0]
    if path.is_dir():
        for child in path.iterdir():
            remove_generated(child, root, totals)
        path.rmdir()
    else:
        size = path.stat().st_size
        path.unlink()
        totals[0] += 1
        totals[1] += size
    print("REMOVED", path)


def cleanup(include_reports: bool = False) -> None:
    """Reset generated run state after stopping services; preserve source, settings and dependencies.

    Args:
        include_reports: Explicitly include exported Excel reports in the reset.
    """
    stop(keep_ledger=True)
    targets = [
        ROOT / ".verification",
        EXCHANGE / ".verification",
        ROOT / "shm",
        EXCHANGE / "shm",
    ]
    if RUNTIME.is_symlink() or (
        hasattr(RUNTIME, "is_junction") and RUNTIME.is_junction()
    ):
        raise ValueError(f"Cleanup does not follow links: {RUNTIME}")
    if RUNTIME.exists():
        targets.extend(
            path
            for path in RUNTIME.iterdir()
            if include_reports or path.name.casefold() != "exports"
        )
    if include_reports:
        targets.extend([ROOT / "exports", EXCHANGE / "exports"])
    for folder in [
        ROOT / "scripts",
        EXCHANGE / "integration-tests",
        EXCHANGE / "yahoo-client",
    ]:
        targets.extend(
            folder / name for name in ["__pycache__", ".pytest_cache", ".ruff_cache"]
        )
    totals = [0, 0]
    failed = 0
    for path in targets:
        try:
            remove_generated(path, ROOT, totals)
        except (OSError, ValueError) as error:
            failed += 1
            print("FAILED", path, error)
    print("PRESERVED source, configuration and dependencies")
    if not include_reports:
        for folder in (ROOT, EXCHANGE, RUNTIME):
            print("PRESERVED", folder / "exports")
    print(
        f"Removed {totals[0]} files, reclaimed {totals[1]:,} bytes, {failed} failure(s)."
    )
    if failed:
        raise RuntimeError("Cleanup incomplete. Check the failed paths above.")


def run_build(command: list[str], directory: Path) -> None:
    """Run a build/install command in its owning package and propagate a failed exit status."""
    subprocess.run(
        command,
        cwd=directory,
        check=True,
        shell=os.name == "nt" and command[0].lower().endswith(".cmd"),
    )


def wait_ready(url: str, processes: list[subprocess.Popen], predicate=None) -> None:
    """Wait up to 90 seconds for an HTTP readiness condition, failing early on process exit."""
    deadline = time.monotonic() + 90
    while time.monotonic() < deadline:
        if any(process.poll() is not None for process in processes):
            raise RuntimeError("A service exited. See runtime/logs for details.")
        try:
            with urllib.request.urlopen(url, timeout=2) as response:
                data = response.read()
                if predicate is None or predicate(json.loads(data)):
                    return
        except (OSError, ValueError):
            pass
        time.sleep(0.25)
    raise RuntimeError(f"Readiness timed out: {url}")


def start(
    no_build: bool = False, no_browser: bool = False, run_seconds: int = 0
) -> None:
    """Build and start loopback-only services with isolated shared memory and persistent logs.

    Each child has a hidden console. The launcher returns after readiness; stop.bat owns shutdown.
    Any failed startup stops only the children created by this invocation.
    """
    existing = inventory()
    if existing:
        for item in existing:
            report(service_key(item), item["ProcessId"], "ALREADY RUNNING")
        keys = {service_key(item) for item in existing}
        print(f"{len(keys)} already running, {len(SERVICES) - len(keys)} missing.")
        if keys == SERVICES.keys():
            print(*DASHBOARDS, sep="\n")
            if not no_browser:
                open_dashboards()
            return
        raise RuntimeError(
            "Partial workspace detected. Run stop.bat before restarting."
        )
    for port in PORTS:
        with socket.socket() as probe:
            probe.settimeout(0.5)
            if probe.connect_ex(("127.0.0.1", port)) == 0:
                key = next(
                    (key for key, (_, value) in SERVICES.items() if value == port),
                    "order-gateway",
                )
                report(key, None, f"FAILED - port {port} occupied")
                print("0 services started, 1 failed preflight.")
                raise RuntimeError(
                    f"Port {port} is occupied. Run stop.bat before starting again."
                )
    required = {
        name: shutil.which(name) for name in ["java", "mvn.cmd", "node", "npm.cmd"]
    }
    if not all(required.values()):
        missing = ", ".join(name for name, path in required.items() if not path)
        raise RuntimeError(
            f"Startup preflight failed. Missing from PATH: {missing}. No services started."
        )
    python = EXCHANGE / "yahoo-client/.venv/Scripts/python.exe"
    if not no_build:
        run_build([required["mvn.cmd"], "-q", "package", "-DskipTests"], ROOT)
        run_build([required["npm.cmd"], "ci"], ROOT / "ui")
    if not python.exists():
        run_build([sys.executable, "-m", "venv", str(python.parents[1])], ROOT)
        no_python_dependencies = True
    else:
        no_python_dependencies = False
    if not no_build or no_python_dependencies:
        run_build(
            [str(python), "-m", "pip", "install", "-r", "requirements.txt"],
            EXCHANGE / "yahoo-client",
        )
    logs = RUNTIME / "logs"
    logs.mkdir(parents=True, exist_ok=True)
    shared = RUNTIME / "runs" / str(time.time_ns()) / "shm"
    processes: list[subprocess.Popen] = []
    ledger: list[dict] = []

    active = ""
    ready = 0

    def check(url: str, predicate=None) -> None:
        """Count the active service as ready once its health check passes."""
        nonlocal ready
        wait_ready(url, processes, predicate)
        report(active, processes[-1].pid, "READY")
        ready += 1

    def launch(name: str, command: list[str], directory: Path) -> None:
        """Launch one owned child and atomically publish the current process ledger."""
        nonlocal active
        active = name
        report(name, None, "STARTING")
        with (logs / f"{name}.log").open("w", encoding="utf-8") as output:
            process = subprocess.Popen(
                command,
                cwd=directory,
                stdout=output,
                stderr=subprocess.STDOUT,
                creationflags=HIDDEN,
            )
        processes.append(process)
        report(name, process.pid, "WAITING")
        ledger.append({"name": name, "pid": process.pid, "command": command})
        temporary = RUNTIME / "services.json.tmp"
        temporary.write_text(json.dumps(ledger, indent=2), encoding="utf-8")
        temporary.replace(RUNTIME / "services.json")

    try:
        launch(
            "yahoo",
            [
                str(python),
                "-m",
                "uvicorn",
                "main:app",
                "--host",
                "127.0.0.1",
                "--port",
                "8001",
            ],
            EXCHANGE / "yahoo-client",
        )
        check("http://127.0.0.1:8001/health")
        java = [
            required["java"],
            "--add-opens",
            "java.base/jdk.internal.misc=ALL-UNNAMED",
            "-jar",
        ]
        common = [
            f"--replay-exchange.config-dir={EXCHANGE / 'config'}",
            f"--replay-exchange.shm-dir={shared}",
            f"--replay-exchange.export-dir={RUNTIME / 'exports'}",
        ]
        for service, port, endpoint in [
            ("system-control", 8080, "/api/run/status"),
            ("market-data", 8081, "/api/fix/status"),
        ]:
            launch(
                service,
                java
                + [str(EXCHANGE / service / "target" / f"{service}-0.1.0-SNAPSHOT.jar")]
                + common,
                EXCHANGE,
            )
            check(f"http://127.0.0.1:{port}{endpoint}")
        launch(
            "engine",
            java
            + [
                str(
                    EXCHANGE
                    / "matching-engine/target/matching-engine-0.1.0-SNAPSHOT.jar"
                ),
                f"--config-dir={EXCHANGE / 'config'}",
                f"--shm-dir={shared}",
            ],
            EXCHANGE,
        )
        check(
            "http://127.0.0.1:8080/api/run/status", lambda data: data.get("engineReady")
        )
        for service, port, endpoint, store in [
            ("order-gateway", 8084, "/api/gateway/status", "fix-store-dir"),
            ("order-verification", 8083, "/api/verification", "verification-store-dir"),
        ]:
            launch(
                service,
                java
                + [
                    str(
                        ROOT
                        / "trading/order-service/target/order-service-0.1.0-SNAPSHOT-app.jar"
                        if service == "order-verification"
                        else EXCHANGE
                        / service
                        / "target"
                        / f"{service}-0.1.0-SNAPSHOT-app.jar"
                    )
                ]
                + common
                + [f"--replay-exchange.{store}={RUNTIME / (service + '-fix')}"],
                EXCHANGE,
            )
            check(f"http://127.0.0.1:{port}{endpoint}")
        launch(
            "ui",
            [
                required["node"],
                str(ROOT / "ui/node_modules/vite/bin/vite.js"),
                "--host",
                "127.0.0.1",
            ],
            ROOT / "ui",
        )
        check("http://127.0.0.1:5173/")
        print(f"{ready} services ready, 0 failed.")
        print(*DASHBOARDS, sep="\n")
        print(
            "Use scripts/stop.bat to stop all services, or scripts/cleanup.bat for a fresh run."
        )
        if not no_browser:
            open_dashboards()
        if run_seconds:
            time.sleep(run_seconds)
            stop()
    except BaseException as error:
        failed = [
            entry for entry, child in zip(ledger, processes) if child.poll() is not None
        ]
        if not failed and ready < len(SERVICES):
            failed = [
                {
                    "name": active,
                    "pid": ledger[-1]["pid"]
                    if ledger and ledger[-1]["name"] == active
                    else None,
                }
            ]
        for entry in failed:
            report(
                entry["name"],
                entry["pid"],
                f"FAILED {error} - see {logs / (entry['name'] + '.log')}",
            )
        print(f"{ready} reached readiness, {len(failed)} failed. Rolling back startup.")
        for process in reversed(processes):
            if process.poll() is None:
                subprocess.run(
                    ["taskkill", "/PID", str(process.pid), "/T", "/F"],
                    capture_output=True,
                    creationflags=HIDDEN,
                    check=False,
                )
        (RUNTIME / "services.json").unlink(missing_ok=True)
        raise


def open_dashboards() -> None:
    """Open each dashboard once at startup in the default browser."""
    for url in DASHBOARDS:
        webbrowser.open_new_tab(url)


def main() -> int:
    """Route batch entry points and print concise actionable errors with nonzero exit status."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["start", "stop", "cleanup", "status"])
    parser.add_argument("--no-build", action="store_true")
    parser.add_argument("--no-browser", action="store_true")
    parser.add_argument("--run-seconds", type=int, default=0)
    parser.add_argument("--include-reports", action="store_true")
    args = parser.parse_args()
    print(f"=== REPLAY EXCHANGE - {args.action.upper()} ===")
    try:
        if args.action == "start":
            start(args.no_build, args.no_browser, args.run_seconds)
        elif args.action == "stop":
            stop()
        elif args.action == "cleanup":
            cleanup(args.include_reports)
        else:
            for item in process_inventory():
                if is_workspace_service(item):
                    print(item["ProcessId"], item["Name"])
        return 0
    except (Exception, KeyboardInterrupt) as error:
        print(f"Error: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
