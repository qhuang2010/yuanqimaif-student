"""
将本地 SQLite 或 PostgreSQL 数据同步到目标 PostgreSQL。

默认用于把项目根目录下的 sql_app.db 导入当前运行中的 PostgreSQL。
也支持把一个 PostgreSQL 源库导入另一个 PostgreSQL 目标库。
会按目标库现有表结构做字段交集迁移，并保留主键，最后重置序列。
"""

from __future__ import annotations

import argparse
import json
import sqlite3
from pathlib import Path
from typing import Iterable

import psycopg2
from psycopg2 import sql
from psycopg2.extras import Json


TABLE_ORDER = [
    "users",
    "practitioners",
    "patients",
    "medical_records",
    "medical_record_photos",
    "record_permissions",
]


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="同步 SQLite / PostgreSQL 到 PostgreSQL")
    parser.add_argument(
        "--source-type",
        choices=["sqlite", "postgres"],
        default="sqlite",
        help="源数据库类型，默认 sqlite",
    )
    parser.add_argument(
        "--sqlite-path",
        default=str(Path(__file__).resolve().parents[1] / "sql_app.db"),
        help="SQLite 文件路径，默认是项目根目录的 sql_app.db",
    )
    parser.add_argument("--source-pg-host", default="127.0.0.1", help="源 PostgreSQL 主机")
    parser.add_argument("--source-pg-port", default=5432, type=int, help="源 PostgreSQL 端口")
    parser.add_argument("--source-pg-db", default="chinesemed", help="源 PostgreSQL 数据库名")
    parser.add_argument("--source-pg-user", default="postgres", help="源 PostgreSQL 用户名")
    parser.add_argument("--source-pg-password", default="123456", help="源 PostgreSQL 密码")
    parser.add_argument("--pg-host", default="127.0.0.1", help="PostgreSQL 主机")
    parser.add_argument("--pg-port", default=5432, type=int, help="PostgreSQL 端口")
    parser.add_argument("--pg-db", default="chinesemed", help="PostgreSQL 数据库名")
    parser.add_argument("--pg-user", default="postgres", help="PostgreSQL 用户名")
    parser.add_argument("--pg-password", default="Chinesemed_2026_DB", help="PostgreSQL 密码")
    parser.add_argument(
        "--truncate",
        action="store_true",
        help="导入前清空目标表。首次完整迁移建议开启。",
    )
    return parser.parse_args()


def sqlite_table_columns(conn: sqlite3.Connection, table: str) -> list[str]:
    rows = conn.execute(f"PRAGMA table_info({table})").fetchall()
    return [row[1] for row in rows]


def postgres_table_columns(conn, table: str) -> list[str]:
    with conn.cursor() as cur:
        cur.execute(
            """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = %s
            ORDER BY ordinal_position
            """,
            (table,),
        )
        return [row[0] for row in cur.fetchall()]


def table_exists_postgres(conn, table: str) -> bool:
    with conn.cursor() as cur:
        cur.execute(
            """
            SELECT 1
            FROM information_schema.tables
            WHERE table_schema = 'public' AND table_name = %s
            """,
            (table,),
        )
        return cur.fetchone() is not None


def table_exists_sqlite(conn: sqlite3.Connection, table: str) -> bool:
    row = conn.execute(
        "SELECT 1 FROM sqlite_master WHERE type='table' AND name = ?",
        (table,),
    ).fetchone()
    return row is not None


def coerce_value(value):
    if value is None:
        return None
    if isinstance(value, bytes):
        return value.decode("utf-8")
    if isinstance(value, (dict, list)):
        return Json(value)
    if isinstance(value, str):
        stripped = value.strip()
        if stripped.startswith("{") or stripped.startswith("["):
            try:
                return Json(json.loads(value))
            except json.JSONDecodeError:
                return value
    return value


def fetch_rows_sqlite(conn: sqlite3.Connection, table: str, columns: list[str]) -> list[tuple]:
    select_sql = f"SELECT {', '.join(columns)} FROM {table}"
    return conn.execute(select_sql).fetchall()


def fetch_rows_postgres(conn, table: str, columns: list[str]) -> list[tuple]:
    with conn.cursor() as cur:
        cur.execute(
            sql.SQL("SELECT {} FROM {}").format(
                sql.SQL(", ").join(sql.Identifier(column) for column in columns),
                sql.Identifier(table),
            )
        )
        return cur.fetchall()


def chunked(items: list[tuple], size: int = 200) -> Iterable[list[tuple]]:
    for idx in range(0, len(items), size):
        yield items[idx : idx + size]


def truncate_tables(pg_conn) -> None:
    existing_tables = [
        table for table in TABLE_ORDER if table_exists_postgres(pg_conn, table)
    ]
    if not existing_tables:
        print("目标 PostgreSQL 中还没有业务表，跳过 TRUNCATE。")
        return

    with pg_conn.cursor() as cur:
        cur.execute(
            sql.SQL("TRUNCATE TABLE {} RESTART IDENTITY CASCADE").format(
                sql.SQL(", ").join(sql.Identifier(table) for table in existing_tables)
            )
        )
    pg_conn.commit()


def reset_sequences(pg_conn, table: str) -> None:
    with pg_conn.cursor() as cur:
        cur.execute(
            """
            SELECT pg_get_serial_sequence(%s, 'id')
            """,
            (f"public.{table}",),
        )
        row = cur.fetchone()
        if not row or not row[0]:
            return
        sequence_name = row[0]
        cur.execute(
            sql.SQL(
                "SELECT setval(%s, COALESCE((SELECT MAX(id) FROM {}), 1), true)"
            ).format(sql.Identifier(table)),
            (sequence_name,),
        )
    pg_conn.commit()


def migrate_table(source_conn, source_type: str, pg_conn, table: str) -> None:
    if source_type == "sqlite":
        if not table_exists_sqlite(source_conn, table):
            print(f"- 跳过 {table}: SQLite 中不存在该表")
            return
        source_columns = sqlite_table_columns(source_conn, table)
        rows = fetch_rows_sqlite(source_conn, table, source_columns)
    else:
        if not table_exists_postgres(source_conn, table):
            print(f"- 跳过 {table}: 源 PostgreSQL 中不存在该表")
            return
        source_columns = postgres_table_columns(source_conn, table)
        rows = fetch_rows_postgres(source_conn, table, source_columns)

    pg_columns = postgres_table_columns(pg_conn, table)
    common_columns = [column for column in source_columns if column in pg_columns]

    if not common_columns:
        print(f"- 跳过 {table}: 没有可迁移的公共字段")
        return

    if source_type == "sqlite":
        rows = fetch_rows_sqlite(source_conn, table, common_columns)
    else:
        rows = fetch_rows_postgres(source_conn, table, common_columns)

    if not rows:
        print(f"- {table}: 没有数据")
        return

    insert_columns = sql.SQL(", ").join(sql.Identifier(col) for col in common_columns)
    placeholders = sql.SQL(", ").join(sql.Placeholder() for _ in common_columns)
    update_columns = [col for col in common_columns if col != "id"]

    if "id" in common_columns:
        conflict_sql = sql.SQL(
            " ON CONFLICT (id) DO UPDATE SET {}"
        ).format(
            sql.SQL(", ").join(
                sql.SQL("{} = EXCLUDED.{}").format(
                    sql.Identifier(col), sql.Identifier(col)
                )
                for col in update_columns
            )
        ) if update_columns else sql.SQL(" ON CONFLICT (id) DO NOTHING")
    else:
        conflict_sql = sql.SQL("")

    insert_sql = sql.SQL("INSERT INTO {} ({}) VALUES ({})").format(
        sql.Identifier(table),
        insert_columns,
        placeholders,
    ) + conflict_sql

    normalized_rows = [tuple(coerce_value(value) for value in row) for row in rows]

    with pg_conn.cursor() as cur:
        for batch in chunked(normalized_rows):
            for row in batch:
                cur.execute(insert_sql, row)
    pg_conn.commit()
    reset_sequences(pg_conn, table)
    print(f"- {table}: 已同步 {len(rows)} 条")


def main() -> None:
    args = parse_args()
    if args.source_type == "sqlite":
        sqlite_path = Path(args.sqlite_path).resolve()
        if not sqlite_path.exists():
            raise FileNotFoundError(f"找不到 SQLite 文件: {sqlite_path}")
        source_conn = sqlite3.connect(str(sqlite_path))
        source_conn.row_factory = sqlite3.Row
        source_description = str(sqlite_path)
    else:
        source_conn = psycopg2.connect(
            dbname=args.source_pg_db,
            user=args.source_pg_user,
            password=args.source_pg_password,
            host=args.source_pg_host,
            port=args.source_pg_port,
        )
        source_description = (
            f"postgresql://{args.source_pg_user}@{args.source_pg_host}:{args.source_pg_port}/{args.source_pg_db}"
        )

    pg_conn = psycopg2.connect(
        dbname=args.pg_db,
        user=args.pg_user,
        password=args.pg_password,
        host=args.pg_host,
        port=args.pg_port,
    )

    try:
        existing_target_tables = [
            table for table in TABLE_ORDER if table_exists_postgres(pg_conn, table)
        ]
        if not existing_target_tables:
            raise RuntimeError(
                "目标 PostgreSQL 还没有创建业务表，请先在云服务器执行 Base.metadata.create_all。"
            )

        if args.truncate:
            print("先清空目标 PostgreSQL 表...")
            truncate_tables(pg_conn)

        print(f"开始从 {source_description} 同步数据到 PostgreSQL...")
        for table in TABLE_ORDER:
            migrate_table(source_conn, args.source_type, pg_conn, table)
        print("✅ 同步完成")
    finally:
        source_conn.close()
        pg_conn.close()


if __name__ == "__main__":
    main()
