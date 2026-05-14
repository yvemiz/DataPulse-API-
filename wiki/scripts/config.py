"""Configuration loader for wiki scripts.

Loads settings from .env file (located in the parent wiki/ directory)
with fallback to environment variables.
"""

import os
from pathlib import Path
from dotenv import load_dotenv

# Locate the .env file in the wiki/ root (one level above scripts/)
_SCRIPT_DIR = Path(__file__).resolve().parent
WIKI_ROOT_DIR = _SCRIPT_DIR.parent  # /wiki/

load_dotenv(WIKI_ROOT_DIR / '.env')


def get_str(key: str, default: str = '') -> str:
    return os.getenv(key, default)


def get_int(key: str, default: int = 0) -> int:
    try:
        return int(os.getenv(key, default))
    except (ValueError, TypeError):
        return default


# --- DeepSeek ---
DEEPSEEK_API_KEY = get_str('DEEPSEEK_API_KEY', '')
DEEPSEEK_BASE_URL = get_str('DEEPSEEK_BASE_URL', 'https://api.deepseek.com/v1')
DEEPSEEK_MODEL = get_str('DEEPSEEK_MODEL', 'deepseek-chat')

# --- MySQL ---
DB_HOST = get_str('DB_HOST', 'localhost')
DB_PORT = get_int('DB_PORT', 3306)
DB_NAME = get_str('DB_NAME', 'api_store')
DB_USER = get_str('DB_USER', 'root')
DB_PASSWORD = get_str('DB_PASSWORD', '')

# --- Wiki paths ---
WIKI_ROOT = WIKI_ROOT_DIR / get_str('WIKI_ROOT', 'wiki')
# e.g. /wiki/wiki/entities/, /wiki/wiki/sources/
WIKI_ENTITIES = WIKI_ROOT / 'entities'
WIKI_SOURCES = WIKI_ROOT / 'sources'
WIKI_CONCEPTS = WIKI_ROOT / 'concepts'
WIKI_INDEX = WIKI_ROOT / 'index.md'
WIKI_LOG = WIKI_ROOT / 'log.md'
