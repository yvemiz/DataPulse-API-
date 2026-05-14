"""Wiki file system operations.

Manages reading and writing markdown wiki pages, the index, and the log.
"""

import re
import shutil
from datetime import datetime
from pathlib import Path
from typing import Optional

from . import config


def ensure_directories():
    """Create wiki subdirectories if they don't exist."""
    config.WIKI_ENTITIES.mkdir(parents=True, exist_ok=True)
    config.WIKI_SOURCES.mkdir(parents=True, exist_ok=True)
    config.WIKI_CONCEPTS.mkdir(parents=True, exist_ok=True)


def safe_filename(name: str) -> str:
    """Convert a name to a safe wiki filename."""
    # Replace problematic characters
    name = re.sub(r'[<>:"/\\|?*]', '_', name)
    name = re.sub(r'\s+', '_', name)
    # Limit length
    return name[:100]


def write_wiki_page(filepath: Path, title: str, page_type: str,
                    content: str, tags: list = None, sources: list = None):
    """Write a wiki page with YAML frontmatter."""
    ensure_directories()
    tags_str = ', '.join(tags) if tags else ''
    sources_str = ', '.join(sources) if sources else ''
    frontmatter = (
        "---\n"
        f'title: "{title}"\n'
        f"type: {page_type}\n"
        f'last_updated: {datetime.now().strftime("%Y-%m-%d")}\n'
    )
    if tags_str:
        frontmatter += f"tags: [{tags_str}]\n"
    if sources_str:
        frontmatter += f"sources: [{sources_str}]\n"
    frontmatter += "---\n\n"

    filepath.parent.mkdir(parents=True, exist_ok=True)
    filepath.write_text(frontmatter + content, encoding='utf-8')


def read_wiki_page(filename: str) -> Optional[str]:
    """Read a wiki page by filename (without .md)."""
    # Search in entities, sources, concepts
    for subdir in [config.WIKI_ENTITIES, config.WIKI_SOURCES, config.WIKI_CONCEPTS]:
        path = subdir / f"{filename}.md"
        if path.exists():
            return path.read_text(encoding='utf-8')
    return None


def read_wiki_page_by_path(relative_path: str) -> Optional[str]:
    """Read a wiki page by relative path like 'entities/WeatherAPI.md'."""
    path = config.WIKI_ROOT / relative_path
    if path.exists():
        return path.read_text(encoding='utf-8')
    return None


def parse_frontmatter(text: str) -> dict:
    """Parse YAML frontmatter from markdown content into a dict."""
    if not text.startswith('---'):
        return {}
    parts = text.split('---', 2)
    if len(parts) < 3:
        return {}
    result = {}
    for line in parts[1].strip().split('\n'):
        line = line.strip()
        if ':' in line:
            key, _, value = line.partition(':')
            result[key.strip()] = value.strip().strip('"\'')
    return result


def extract_source_id(frontmatter: dict) -> str:
    """Extract API/forum post ID from frontmatter sources field.

    The sources field format: "api_metadata:uuid" or "api_forum_post:uuid"
    """
    sources = frontmatter.get('sources', '')
    if ':' in sources:
        return sources.split(':')[-1].rstrip(']').strip()
    return ''


def strip_frontmatter(text: str) -> str:
    """Remove YAML frontmatter from markdown content."""
    if text.startswith('---'):
        parts = text.split('---', 2)
        if len(parts) >= 3:
            return parts[2].strip()
    return text


def update_index(title: str, description: str, category: str):
    """Add or update an entry in wiki/index.md."""
    ensure_directories()
    config.WIKI_INDEX.parent.mkdir(parents=True, exist_ok=True)

    entry = f"- [[{title}]] — {description}\n"

    if config.WIKI_INDEX.exists():
        content = config.WIKI_INDEX.read_text(encoding='utf-8')
        # Check if entry already exists, skip if so
        if f"[[{title}]]" in content:
            return
        # Find the right category section or append
        section_header = f"## {category}\n"
        if section_header in content:
            # Insert after the section header (find the next ## or end)
            lines = content.split('\n')
            new_lines = []
            inserted = False
            for i, line in enumerate(lines):
                new_lines.append(line)
                if line.strip() == section_header.strip() and not inserted:
                    # Find where to insert: after the header and any existing entries
                    insert_pos = i + 1
                    while insert_pos < len(lines) and lines[insert_pos].strip().startswith('- [['):
                        insert_pos += 1
                    new_lines.insert(insert_pos, entry.strip())
                    inserted = True
            content = '\n'.join(new_lines)
        else:
            content += f"\n{section_header}\n{entry}"
    else:
        content = f"# Wiki Index\n\n## {category}\n\n{entry}"

    config.WIKI_INDEX.write_text(content, encoding='utf-8')


def append_log(operation: str, details: str):
    """Append an entry to wiki/log.md."""
    ensure_directories()
    config.WIKI_LOG.parent.mkdir(parents=True, exist_ok=True)

    date_str = datetime.now().strftime("%Y-%m-%d %H:%M")
    entry = f"## [{date_str}] {operation} | {details}\n\n"

    if config.WIKI_LOG.exists():
        content = config.WIKI_LOG.read_text(encoding='utf-8')
        content = entry + content  # newest first
    else:
        content = f"# Operation Log\n\n{entry}"

    config.WIKI_LOG.write_text(content, encoding='utf-8')


def search_index(query: str) -> list[dict]:
    """Search wiki/index.md for pages matching the query text."""
    if not config.WIKI_INDEX.exists():
        return []

    content = config.WIKI_INDEX.read_text(encoding='utf-8')
    results = []
    query_lower = query.lower()

    # Parse entries: "- [[Title]] — Description"
    for line in content.split('\n'):
        line = line.strip()
        m = re.match(r'^- \[\[(.+?)\]\]\s*[—\-–]\s*(.+)$', line)
        if m:
            title = m.group(1)
            desc = m.group(2)
            if query_lower in title.lower() or query_lower in desc.lower():
                results.append({'title': title, 'description': desc})

    return results


def list_all_pages() -> list[dict]:
    """List all wiki pages with their type and path."""
    pages = []
    for subdir_name, subdir_path in [('entities', config.WIKI_ENTITIES),
                                     ('sources', config.WIKI_SOURCES),
                                     ('concepts', config.WIKI_CONCEPTS)]:
        if subdir_path.exists():
            for f in sorted(subdir_path.glob('*.md')):
                pages.append({
                    'title': f.stem,
                    'type': subdir_name,
                    'path': str(f.relative_to(config.WIKI_ROOT)),
                })
    return pages


def extract_wikilinks(text: str) -> list[str]:
    """Extract [[wikilinks]] from markdown content."""
    return re.findall(r'\[\[(.+?)\]\]', text)
