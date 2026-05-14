"""Ingest approved APIs and forum posts into the wiki knowledge base.

Reads from the database, generates wiki pages via DeepSeek,
and updates the wiki index and log.

Usage:
    python -m scripts.ingest            # Incremental (new content only)
    python -m scripts.ingest --full     # Full re-ingest
    python -m scripts.ingest --type api # Only APIs
"""

import json
import sys
import argparse
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from scripts import config, db, wiki_fs
from scripts.llm import safe_chat


API_INGEST_PROMPT = (
    "你是一个API文档库的维护者。请根据以下API信息，创建一篇简洁的API文档wiki页面。\n\n"
    "要求：\n"
    "1. 用中文撰写\n"
    "2. 包含：API名称、功能描述、调用方式（URL和方法）、参数说明\n"
    "3. 使用 [[相关概念]] 格式添加双向链接到相关技术概念\n"
    "4. 在末尾添加 `## 关联连接` 区域\n"
    "5. 输出纯 Markdown 格式（不要包含YAML frontmatter，不要用代码块包裹）"
)

FORUM_INGEST_PROMPT = (
    "你是一个知识库维护者。请根据以下论坛帖子的内容，创建一篇知识摘要wiki页面。\n\n"
    "要求：\n"
    "1. 用中文撰写\n"
    "2. 提炼帖子的核心观点和有用信息\n"
    "3. 使用 [[相关概念]] 格式添加双向链接\n"
    "4. 在末尾添加 `## 关联连接` 区域\n"
    "5. 输出纯 Markdown 格式（不要包含YAML frontmatter，不要用代码块包裹）"
)


def ingest_apis(ingested_ids: set) -> dict:
    """Ingest approved APIs that haven't been ingested yet."""
    stats = {"processed": 0, "skipped": 0, "errors": 0, "files": []}

    apis = db.get_approved_apis()
    for api in apis:
        api_id = api['api_id']
        if api_id in ingested_ids:
            stats["skipped"] += 1
            continue

        api_name = api['api_name'] or f"API_{api_id[:8]}"
        filename = wiki_fs.safe_filename(api_name)

        # Build prompt with API details
        tags = api.get('tags', '') or ''
        params = api.get('params', '') or ''
        desc = api.get('description', '') or '暂无描述'

        user_prompt = (
            f"API名称：{api_name}\n"
            f"功能描述：{desc}\n"
            f"调用URL：{api.get('call_url', '')}\n"
            f"请求方法：{api.get('request_method', '')}\n"
            f"标签：{tags}\n"
            f"参数：{params}\n"
        )

        result = safe_chat(API_INGEST_PROMPT, user_prompt, temperature=0.3, max_tokens=2048)

        if result["status"] == "success":
            filepath = config.WIKI_ENTITIES / f"{filename}.md"
            wiki_fs.write_wiki_page(
                filepath=filepath,
                title=api_name,
                page_type="entity",
                content=result["content"],
                tags=[t.strip() for t in tags.strip('[]" ').split(',') if t.strip()],
                sources=[f"api_metadata:{api_id}"],
            )
            wiki_fs.update_index(api_name, desc[:80], "Entities")
            db.save_ingest_log("API", api_id, f"entities/{filename}.md", 1)
            stats["processed"] += 1
            stats["files"].append(f"entities/{filename}.md")
        else:
            db.save_ingest_log("API", api_id, "", 0, result.get("error", ""))
            stats["errors"] += 1

    return stats


def ingest_forum_posts(ingested_ids: set) -> dict:
    """Ingest approved forum posts that haven't been ingested yet."""
    stats = {"processed": 0, "skipped": 0, "errors": 0, "files": []}

    posts = db.get_approved_forum_posts()
    for post in posts:
        post_id = post['post_id']
        if post_id in ingested_ids:
            stats["skipped"] += 1
            continue

        title = post['title'] or f"Post_{post_id[:8]}"
        filename = wiki_fs.safe_filename(f"摘要-{title}")

        user_prompt = (
            f"帖子标题：{title}\n"
            f"帖子内容：{post.get('content', '暂无内容')}\n"
        )

        result = safe_chat(FORUM_INGEST_PROMPT, user_prompt, temperature=0.3, max_tokens=2048)

        if result["status"] == "success":
            filepath = config.WIKI_SOURCES / f"{filename}.md"
            wiki_fs.write_wiki_page(
                filepath=filepath,
                title=f"摘要-{title}",
                page_type="source",
                content=result["content"],
                sources=[f"api_forum_post:{post_id}"],
            )
            wiki_fs.update_index(f"摘要-{title}", f"论坛帖子：{title[:50]}", "Sources")
            db.save_ingest_log("FORUM_POST", post_id, f"sources/{filename}.md", 1)
            stats["processed"] += 1
            stats["files"].append(f"sources/{filename}.md")
        else:
            db.save_ingest_log("FORUM_POST", post_id, "", 0, result.get("error", ""))
            stats["errors"] += 1

    return stats


def main():
    parser = argparse.ArgumentParser(description="Ingest approved content into wiki")
    parser.add_argument("--full", action="store_true", help="Full re-ingest")
    parser.add_argument("--type", choices=["api", "forum"], help="Only ingest specific type")
    args = parser.parse_args()

    wiki_fs.ensure_directories()

    total = {"processed": 0, "skipped": 0, "errors": 0, "files": []}

    # Determine which IDs are already ingested
    api_ingested = set() if args.full else db.get_ingested_ids("API")
    forum_ingested = set() if args.full else db.get_ingested_ids("FORUM_POST")

    if not args.type or args.type == "api":
        print("[INFO] Ingesting APIs...", file=sys.stderr)
        stats = ingest_apis(api_ingested)
        for k in total:
            total[k] += stats[k]

    if not args.type or args.type == "forum":
        print("[INFO] Ingesting forum posts...", file=sys.stderr)
        stats = ingest_forum_posts(forum_ingested)
        for k in total:
            total[k] += stats[k]

    # Update operation log
    if total["processed"] > 0:
        wiki_fs.append_log(
            "ingest",
            f"新增 {total['processed']} 篇，跳过 {total['skipped']} 篇，"
            f"错误 {total['errors']} 篇 | 文件: {', '.join(total['files'][:10])}{'...' if len(total['files']) > 10 else ''}"
        )

    print(json.dumps({"status": "success", **total}, ensure_ascii=False))


if __name__ == '__main__':
    main()
