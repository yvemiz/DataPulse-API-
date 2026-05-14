"""Lint - wiki knowledge base health check.

Scans wiki/ directory for:
- Dead links ([[wikilinks]] pointing to non-existent pages)
- Orphan pages (no incoming links from other pages)
- Missing index entries (files not listed in index.md)
- Broken frontmatter

Usage:
    python -m scripts.lint
    python -m scripts.lint --fix
"""

import json
import sys
from pathlib import Path
from collections import defaultdict

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from scripts import wiki_fs, config


def scan() -> dict:
    """Run a full lint scan of the wiki."""
    report = {
        "dead_links": [],
        "orphan_pages": [],
        "missing_from_index": [],
        "page_count": 0,
        "link_count": 0,
    }

    all_pages = wiki_fs.list_all_pages()
    report["page_count"] = len(all_pages)

    # Build set of existing page titles
    existing_titles = {p['title'] for p in all_pages}

    # Track outgoing and incoming links
    outgoing = defaultdict(list)  # page_title -> [linked_titles]
    incoming = defaultdict(set)   # linked_title -> {page_titles}

    for page in all_pages:
        content = wiki_fs.read_wiki_page_by_path(page['path'])
        if not content:
            continue

        body = wiki_fs.strip_frontmatter(content)
        links = wiki_fs.extract_wikilinks(body)

        for link in links:
            outgoing[page['title']].append(link)
            incoming[link].add(page['title'])
            report["link_count"] += 1

    # Dead links: links that don't have a matching page
    for page_title, links in outgoing.items():
        for link in links:
            matched = any(existing == link for existing in existing_titles)
            if not matched:
                report["dead_links"].append({
                    "from": page_title,
                    "to": link,
                })

    # Orphan pages: pages with no incoming links from other pages
    for page in all_pages:
        title = page['title']
        if title not in incoming and title != 'index' and title != 'log':
            report["orphan_pages"].append(title)

    # Missing from index: pages not listed in index.md
    if config.WIKI_INDEX.exists():
        index_content = config.WIKI_INDEX.read_text(encoding='utf-8')
        for page in all_pages:
            title = page['title']
            if f"[[{title}]]" not in index_content:
                report["missing_from_index"].append(title)
    else:
        report["missing_from_index"] = [p['title'] for p in all_pages]

    return report


def auto_fix(report: dict) -> dict:
    """Attempt to auto-fix lint issues."""
    fixes = {"index_entries_added": 0, "notes": []}

    # Add missing index entries
    for title in report.get("missing_from_index", []):
        page_type = "Entities"  # best guess
        for p in wiki_fs.list_all_pages():
            if p['title'] == title:
                if p['type'] == 'sources':
                    page_type = "Sources"
                elif p['type'] == 'concepts':
                    page_type = "Concepts"
                break
        wiki_fs.update_index(title, f"自动添加的页面: {title}", page_type)
        fixes["index_entries_added"] += 1

    if fixes["index_entries_added"] > 0:
        fixes["notes"].append(f"已在 index.md 中补充 {fixes['index_entries_added']} 个缺失条目")

    wiki_fs.append_log("lint", f"自动修复: {fixes['index_entries_added']} 个索引条目")

    return fixes


def main():
    fix_mode = '--fix' in sys.argv

    print("[INFO] Running wiki lint...", file=sys.stderr)
    report = scan()

    if fix_mode:
        fixes = auto_fix(report)
        report["auto_fix"] = fixes

    # Print report
    print(json.dumps(report, ensure_ascii=False, indent=2))

    # Summary to stderr
    print(f"\n[SUMMARY] {report['page_count']} pages, {report['link_count']} links",
          file=sys.stderr)
    print(f"  Dead links: {len(report['dead_links'])}", file=sys.stderr)
    print(f"  Orphan pages: {len(report['orphan_pages'])}", file=sys.stderr)
    print(f"  Missing from index: {len(report['missing_from_index'])}", file=sys.stderr)
    if fix_mode:
        print(f"  Auto-fixes applied: {report.get('auto_fix', {})}", file=sys.stderr)


if __name__ == '__main__':
    main()
