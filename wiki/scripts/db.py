"""Database access for wiki ingestion.

Queries approved APIs and forum posts from the api_store database.
"""

from datetime import datetime
from typing import Optional

import pymysql
from pymysql.cursors import DictCursor

from . import config


def get_connection():
    """Create a new MySQL connection."""
    return pymysql.connect(
        host=config.DB_HOST,
        port=config.DB_PORT,
        user=config.DB_USER,
        password=config.DB_PASSWORD,
        database=config.DB_NAME,
        charset='utf8mb4',
        cursorclass=DictCursor,
    )


def get_approved_apis(last_ingest_time: Optional[datetime] = None) -> list:
    """Fetch approved APIs (status=1). Optionally filter by last ingest time."""
    conn = get_connection()
    try:
        with conn.cursor() as cur:
            sql = """
                SELECT api_id, api_name, description, tags, params,
                       call_url, request_method, category_id, create_time, update_time
                FROM api_metadata
                WHERE status = 1
            """
            params = []
            if last_ingest_time:
                sql += " AND update_time >= %s"
                params.append(last_ingest_time)
            sql += " ORDER BY update_time DESC"
            cur.execute(sql, params)
            return cur.fetchall()
    finally:
        conn.close()


def get_approved_forum_posts(last_ingest_time: Optional[datetime] = None) -> list:
    """Fetch approved forum posts (status=1). Optionally filter by last ingest time."""
    conn = get_connection()
    try:
        with conn.cursor() as cur:
            sql = """
                SELECT post_id, title, content, category_id, user_id,
                       create_time, update_time, view_count, like_count
                FROM api_forum_post
                WHERE status = 1
            """
            params = []
            if last_ingest_time:
                sql += " AND update_time >= %s"
                params.append(last_ingest_time)
            sql += " ORDER BY update_time DESC"
            cur.execute(sql, params)
            return cur.fetchall()
    finally:
        conn.close()


def save_ingest_log(source_type: str, source_id: str, wiki_file_name: str,
                    status: int = 1, error_message: str = None):
    """Record an ingestion in api_wiki_ingest_log (upsert)."""
    conn = get_connection()
    try:
        with conn.cursor() as cur:
            sql = """
                INSERT INTO api_wiki_ingest_log
                    (ingest_id, source_type, source_id, wiki_file_name, ingest_status, error_message, create_time)
                VALUES (REPLACE(UUID(), '-', ''), %s, %s, %s, %s, %s, NOW())
                ON DUPLICATE KEY UPDATE
                    wiki_file_name = VALUES(wiki_file_name),
                    ingest_status = VALUES(ingest_status),
                    error_message = VALUES(error_message)
            """
            cur.execute(sql, (source_type, source_id, wiki_file_name, status, error_message))
        conn.commit()
    finally:
        conn.close()


def get_last_ingest_time(source_type: str) -> Optional[datetime]:
    """Get the most recent successful ingest time for a source type."""
    conn = get_connection()
    try:
        with conn.cursor() as cur:
            cur.execute(
                "SELECT MAX(create_time) AS last_time FROM api_wiki_ingest_log "
                "WHERE source_type = %s AND ingest_status = 1",
                (source_type,)
            )
            row = cur.fetchone()
            return row['last_time'] if row and row['last_time'] else None
    finally:
        conn.close()


def get_ingested_ids(source_type: str) -> set:
    """Get set of already-ingested source IDs."""
    conn = get_connection()
    try:
        with conn.cursor() as cur:
            cur.execute(
                "SELECT source_id FROM api_wiki_ingest_log "
                "WHERE source_type = %s AND ingest_status = 1",
                (source_type,)
            )
            return {row['source_id'] for row in cur.fetchall()}
    finally:
        conn.close()
