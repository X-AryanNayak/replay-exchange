"""Regression checks for checkout-scoped shutdown and bounded cleanup."""

import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
import workspace


class WorkspaceSafetyTest(unittest.TestCase):
    """Check startup, process ownership and cleanup boundaries."""

    def test_startup_opens_four_dashboards_once(self):
        with patch.object(workspace.webbrowser, "open_new_tab") as opened:
            workspace.open_dashboards()
        self.assertEqual(
            [call.args[0] for call in opened.call_args_list],
            [
                "http://127.0.0.1:5173/exchange",
                "http://127.0.0.1:5173/fix-dashboard",
                "http://127.0.0.1:5173/order-dashboard",
                "http://127.0.0.1:5173/trace",
            ],
        )

    def test_process_selection_keeps_other_repositories_and_runtimes(self):
        root = Path(tempfile.gettempdir()) / "replay-fixture"

        def process(command, name="java.exe"):
            """Build a process inventory entry without starting a service."""
            return {"Name": name, "CommandLine": command, "ProcessId": 123456}

        self.assertTrue(
            workspace.is_workspace_service(
                process(
                    f'java -jar "{root}/exchange/system-control/target/system-control-0.1.0-SNAPSHOT.jar"'
                ),
                root,
            )
        )
        self.assertTrue(
            workspace.is_workspace_service(
                process(
                    f'java -jar "{root}/trading/order-service/target/order-service-0.1.0-SNAPSHOT-app.jar"'
                ),
                root,
            )
        )
        self.assertFalse(
            workspace.is_workspace_service(
                process("java -jar C:/other/exchange/server.jar"), root
            )
        )
        self.assertFalse(
            workspace.is_workspace_service(
                process(
                    f'node "{root}/ui/node_modules/typescript/server.js"', "node.exe"
                ),
                root,
            )
        )
        self.assertFalse(
            workspace.is_workspace_service(
                process(f"echo {root}/exchange/system-control/file", "cmd.exe"), root
            )
        )
        self.assertFalse(
            workspace.is_workspace_service(
                process(f'python "{root}/scripts/workspace.py" stop', "python.exe"),
                root,
            )
        )

    def test_cleanup_refuses_root_and_outside_and_removes_only_generated_target(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            source = root / "source.py"
            source.write_text("keep")
            generated = root / "runtime"
            generated.mkdir()
            (generated / "old.log").write_text("discard")
            with self.assertRaises(ValueError):
                workspace.remove_generated(root, root)
            with self.assertRaises(ValueError):
                workspace.remove_generated(root.parent / "other", root)
            workspace.remove_generated(generated, root)
            self.assertFalse(generated.exists())
            self.assertEqual("keep", source.read_text())

    def test_default_cleanup_preserves_reports_and_configuration(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            runtime = root / "runtime"
            reports = runtime / "exports"
            reports.mkdir(parents=True)
            (reports / "report.xlsx").write_bytes(b"report")
            (runtime / "runs").mkdir()
            (root / ".env").write_text("keep")
            with (
                patch.object(workspace, "ROOT", root),
                patch.object(workspace, "EXCHANGE", root / "exchange"),
                patch.object(workspace, "RUNTIME", runtime),
                patch.object(workspace, "stop"),
            ):
                workspace.cleanup()
            self.assertTrue((reports / "report.xlsx").exists())
            self.assertTrue((root / ".env").exists())
            self.assertFalse((runtime / "runs").exists())

    def test_batch_wrappers_pause_and_keep_exit_code(self):
        for action in ("start", "stop", "cleanup"):
            script = (workspace.ROOT / "scripts" / (action + ".bat")).read_text()
            self.assertIn('set "RESULT=%ERRORLEVEL%"', script)
            self.assertIn("\npause >nul\nexit /b %RESULT%", script)

    def test_recursive_cleanup_counts_bytes(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            path = root / "generated"
            path.mkdir()
            (path / "file").write_bytes(b"1234")
            totals = [0, 0]
            workspace.remove_generated(path, root, totals)
            self.assertEqual(totals, [1, 4])

    def test_stop_detects_survivor(self):
        item = {
            "Name": "node.exe",
            "CommandLine": "vite",
            "ProcessId": 12,
            "CreationDate": "today",
        }
        with (
            patch.object(workspace, "inventory", return_value=[item]),
            patch.object(workspace.subprocess, "run"),
        ):
            with self.assertRaises(RuntimeError):
                workspace.stop()

    def test_partial_start_does_not_launch_duplicates(self):
        item = {"Name": "node.exe", "CommandLine": "vite", "ProcessId": 12}
        with (
            patch.object(workspace, "inventory", return_value=[item]),
            patch.object(workspace.subprocess, "Popen") as launch,
        ):
            with self.assertRaisesRegex(RuntimeError, "Partial workspace"):
                workspace.start()
            launch.assert_not_called()


if __name__ == "__main__":
    unittest.main()
