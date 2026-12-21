"""Unit and integration tests for the Butabu companion operations service."""

from __future__ import annotations

import json
import tempfile
import threading
import unittest
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import urlopen

from ops.server import apply_migrations, check_health, create_server, query_words


class CompanionServerTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmpdir = tempfile.TemporaryDirectory()
        self.db_path = str(Path(self.tmpdir.name) / "test_butabu.db")
        self.server = create_server("127.0.0.1", 0, self.db_path)
        self.port = self.server.server_address[1]
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()

    def tearDown(self) -> None:
        self.server.shutdown()
        self.server.server_close()
        self.thread.join(timeout=3)
        self.tmpdir.cleanup()

    def test_migrations_are_idempotent(self) -> None:
        second_run = apply_migrations(self.db_path)
        self.assertEqual(second_run, [])
        health = check_health(self.db_path)
        self.assertEqual(health["database"], "ok")
        self.assertGreaterEqual(health["wordCount"], 10)

    def test_health_endpoint_returns_200_and_structured_json(self) -> None:
        with urlopen(f"http://127.0.0.1:{self.port}/health") as resp:
            self.assertEqual(resp.status, 200)
            data = json.loads(resp.read().decode("utf-8"))
        self.assertEqual(data["status"], "ok")
        self.assertEqual(data["database"], "ok")
        self.assertGreaterEqual(data["wordCount"], 10)
        self.assertGreaterEqual(data["migrationsApplied"], 1)

    def test_words_endpoint_supports_difficulty_and_category_filters(self) -> None:
        with urlopen(f"http://127.0.0.1:{self.port}/api/words?difficulty=sade") as resp:
            self.assertEqual(resp.status, 200)
            data = json.loads(resp.read().decode("utf-8"))
        self.assertGreater(data["count"], 0)
        for item in data["words"]:
            self.assertEqual(item["difficulty"], "sade")
            self.assertEqual(len(item["prohibitedWords"]), 4)

        animal_words = query_words(self.db_path, category="Heyvan")
        self.assertGreaterEqual(len(animal_words), 3)

    def test_unknown_route_returns_404(self) -> None:
        with self.assertRaises(HTTPError) as ctx:
            urlopen(f"http://127.0.0.1:{self.port}/does-not-exist")
        self.assertEqual(ctx.exception.code, 404)


if __name__ == "__main__":
    unittest.main()
