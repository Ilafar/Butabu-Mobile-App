"""Butabu companion operations service with SQLite migrations, /health, and structured JSON logging."""

from __future__ import annotations

import json
import os
import sqlite3
import sys
import time
from contextlib import closing
from datetime import datetime, timezone
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any
from urllib.parse import parse_qs, urlparse

APP_VERSION = os.environ.get("BUTABU_VERSION", "1.0.0")
DEFAULT_DB_PATH = os.environ.get("BUTABU_DB_PATH", "/data/butabu.db")
MIGRATIONS_DIR = Path(__file__).resolve().parent / "migrations"


def log_json(level: str, event: str, **fields: Any) -> None:
    """Emit a single-line structured JSON log record to stdout."""
    payload = {
        "timestamp": datetime.now(timezone.utc).isoformat(),
        "level": level,
        "service": "butabu-companion",
        "event": event,
        **fields,
    }
    sys.stdout.write(json.dumps(payload, ensure_ascii=False) + "\n")
    sys.stdout.flush()


def apply_migrations(db_path: str) -> list[str]:
    """Apply all pending SQL migration files in sorted order idempotently."""
    Path(db_path).parent.mkdir(parents=True, exist_ok=True)
    applied: list[str] = []

    with closing(sqlite3.connect(db_path)) as conn:
        with conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS schema_migrations (
                    version TEXT PRIMARY KEY,
                    applied_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
                """
            )
            existing = {
                row[0]
                for row in conn.execute("SELECT version FROM schema_migrations").fetchall()
            }

            for sql_file in sorted(MIGRATIONS_DIR.glob("*.sql")):
                version = sql_file.stem
                if version in existing:
                    continue
                sql = sql_file.read_text(encoding="utf-8")
                conn.executescript(sql)
                conn.execute(
                    "INSERT OR IGNORE INTO schema_migrations (version) VALUES (?)",
                    (version,),
                )
                applied.append(version)
    return applied


def query_words(db_path: str, difficulty: str | None = None, category: str | None = None) -> list[dict[str, Any]]:
    """Query words from SQLite using static parameterized queries."""
    diff = difficulty.strip() if difficulty else None
    cat = category.strip() if category else None

    with closing(sqlite3.connect(db_path)) as conn:
        if diff and cat:
            rows = conn.execute(
                "SELECT main_word, category, difficulty, language, prohibited_words "
                "FROM words WHERE LOWER(difficulty) = LOWER(?) AND LOWER(category) = LOWER(?) "
                "ORDER BY id ASC",
                (diff, cat),
            ).fetchall()
        elif diff:
            rows = conn.execute(
                "SELECT main_word, category, difficulty, language, prohibited_words "
                "FROM words WHERE LOWER(difficulty) = LOWER(?) ORDER BY id ASC",
                (diff,),
            ).fetchall()
        elif cat:
            rows = conn.execute(
                "SELECT main_word, category, difficulty, language, prohibited_words "
                "FROM words WHERE LOWER(category) = LOWER(?) ORDER BY id ASC",
                (cat,),
            ).fetchall()
        else:
            rows = conn.execute(
                "SELECT main_word, category, difficulty, language, prohibited_words "
                "FROM words ORDER BY id ASC"
            ).fetchall()

    return [
        {
            "mainWord": row[0],
            "category": row[1],
            "difficulty": row[2],
            "language": row[3],
            "prohibitedWords": json.loads(row[4]),
        }
        for row in rows
    ]


def check_health(db_path: str) -> dict[str, Any]:
    """Verify SQLite connectivity and return health metadata."""
    with closing(sqlite3.connect(db_path)) as conn:
        word_count = conn.execute("SELECT COUNT(*) FROM words").fetchone()[0]
        migration_count = conn.execute("SELECT COUNT(*) FROM schema_migrations").fetchone()[0]

    return {
        "status": "ok",
        "service": "butabu-companion",
        "version": APP_VERSION,
        "database": "ok",
        "wordCount": word_count,
        "migrationsApplied": migration_count,
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }


def make_handler(db_path: str) -> type[BaseHTTPRequestHandler]:
    class ButabuRequestHandler(BaseHTTPRequestHandler):
        def log_message(self, format: str, *args: Any) -> None:  # noqa: A002
            # Suppress default unstructured stderr logging; emit structured JSON instead.
            return

        def _send_json(self, status: HTTPStatus, payload: dict[str, Any], started_at: float) -> None:
            body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
            self.send_response(status.value)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
            log_json(
                "INFO",
                "http_request",
                method=self.command,
                path=self.path,
                status=status.value,
                duration_ms=round((time.perf_counter() - started_at) * 1000, 2),
            )

        def do_GET(self) -> None:  # noqa: N802
            started_at = time.perf_counter()
            parsed = urlparse(self.path)

            if parsed.path == "/health":
                try:
                    self._send_json(HTTPStatus.OK, check_health(db_path), started_at)
                except Exception as exc:  # noqa: BLE001
                    log_json("ERROR", "health_check_failed", error=str(exc))
                    self._send_json(
                        HTTPStatus.SERVICE_UNAVAILABLE,
                        {"status": "error", "database": "unavailable"},
                        started_at,
                    )
                return

            if parsed.path == "/api/words":
                qs = parse_qs(parsed.query)
                difficulty = qs.get("difficulty", [None])[0]
                category = qs.get("category", [None])[0]
                words = query_words(db_path, difficulty=difficulty, category=category)
                self._send_json(
                    HTTPStatus.OK,
                    {"count": len(words), "words": words},
                    started_at,
                )
                return

            if parsed.path == "/":
                self._send_json(
                    HTTPStatus.OK,
                    {
                        "service": "Butabu Companion API",
                        "version": APP_VERSION,
                        "endpoints": ["/health", "/api/words"],
                    },
                    started_at,
                )
                return

            self._send_json(
                HTTPStatus.NOT_FOUND,
                {"error": "not_found", "path": parsed.path},
                started_at,
            )

    return ButabuRequestHandler


def create_server(host: str, port: int, db_path: str) -> ThreadingHTTPServer:
    applied = apply_migrations(db_path)
    log_json("INFO", "migrations_ready", db_path=db_path, newly_applied=applied)
    return ThreadingHTTPServer((host, port), make_handler(db_path))


def main() -> None:
    host = os.environ.get("BUTABU_HOST", "127.0.0.1")
    port = int(os.environ.get("BUTABU_PORT", "8080"))
    server = create_server(host, port, DEFAULT_DB_PATH)
    log_json("INFO", "server_started", host=host, port=port, version=APP_VERSION)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        log_json("INFO", "server_stopping")
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
