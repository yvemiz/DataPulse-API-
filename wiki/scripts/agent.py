"""AI Agent - query handler.

Reads a question from stdin, searches the wiki knowledge base,
and returns an answer synthesized by DeepSeek.

Usage:
    echo "What weather APIs are available?" | python -m scripts.agent
    python -m scripts.agent "What weather APIs are available?"
"""

import json
import sys
from pathlib import Path

# Add parent dir to path so config can find .env
sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from scripts import wiki_fs, config
from scripts.llm import safe_chat


def find_relevant_pages(query: str) -> list[dict]:
    """Search wiki index for pages relevant to the query."""
    # First: search the index
    results = wiki_fs.search_index(query)
    if results:
        return results

    # Second: try each word in the query
    words = [w for w in query.replace('?', '').replace('，', ' ').replace('？', ' ').split() if len(w) > 1]
    for word in words[:5]:
        results = wiki_fs.search_index(word)
        if results:
            return results

    # Third: return all pages if nothing matches
    all_pages = wiki_fs.list_all_pages()
    if all_pages:
        return [{'title': p['title'], 'description': p['type']} for p in all_pages[:10]]

    return []


def read_page_contents(pages: list[dict]) -> str:
    """Read the content of matched wiki pages."""
    contents = []
    for page in pages:
        content = wiki_fs.read_wiki_page(page['title'])
        if content:
            body = wiki_fs.strip_frontmatter(content)
            contents.append(f"## {page['title']}\n\n{body}")
    return '\n\n---\n\n'.join(contents)


def build_page_ids(pages: list[dict]) -> dict:
    """Read frontmatter of matched pages and build {title: source_id} mapping."""
    ids = {}
    for p in pages:
        content = wiki_fs.read_wiki_page(p['title'])
        if content:
            fm = wiki_fs.parse_frontmatter(content)
            sid = wiki_fs.extract_source_id(fm)
            if sid:
                ids[p['title']] = sid
    return ids


def answer_question(question: str) -> dict:
    """Main agent logic: search wiki and answer using LLM."""
    # Find relevant pages
    relevant = find_relevant_pages(question)
    wiki_content = read_page_contents(relevant)
    wiki_files = [p['title'] for p in relevant]

    # Build {title: source_id} mapping from frontmatter
    page_ids = build_page_ids(relevant)

    # If no wiki content found, answer without context
    if not wiki_content.strip():
        system_prompt = (
            "你是一个API市场智能助手。当前知识库为空，还没有收录任何API文档或论坛知识。"
            "请告诉用户知识库还在建设中，并尝试用你的通用知识回答。"
        )
        result = safe_chat(system_prompt, question)
        return {
            "status": result["status"],
            "answer": result["content"],
            "citations": [],
            "wiki_files_read": [],
            "has_wiki_context": False,
        }

    # Build prompt with wiki context
    system_prompt = (
        "你是一个API市场智能助手，帮助用户查找和了解API文档及论坛知识。\n\n"
        "以下是知识库中的相关资料，请基于这些资料回答用户的问题：\n\n"
        f"{wiki_content}\n\n"
        "要求：\n"
        "1. 基于提供的资料回答，不要编造信息\n"
        "2. 引用的API或资料请用 [[名称]] 格式标注\n"
        "3. 如果资料不足以回答问题，请坦诚说明\n"
        "4. 用中文回答"
    )

    result = safe_chat(system_prompt, question)
    answer = result.get("content", "")

    # 从答案中提取实际引用的页面（[[页面名称]]），过滤citations
    cited_titles = []
    for p in relevant:
        title = p['title']
        if f"[[{title}]]" in answer or title in answer:
            cited_titles.append(title)

    # 如果答案中一个 [[wikilink]] 都没匹配到，则返回全部
    if not cited_titles:
        cited_titles = [p['title'] for p in relevant]

    # 构建带ID的citations列表
    citations = []
    for title in cited_titles:
        cit = {"title": title}
        if title in page_ids:
            cit["id"] = page_ids[title]
        citations.append(cit)

    return {
        "status": result["status"],
        "answer": answer,
        "citations": citations,
        "wiki_files_read": wiki_files,
        "has_wiki_context": True,
    }


def main():
    # Read question from argv or stdin
    if len(sys.argv) > 1:
        question = ' '.join(sys.argv[1:])
    else:
        question = sys.stdin.read().strip()

    if not question:
        result = {"status": "error", "answer": "请输入您的问题", "citations": [], "wiki_files_read": []}
        print(json.dumps(result, ensure_ascii=False))
        return

    result = answer_question(question)
    print(json.dumps(result, ensure_ascii=False))


if __name__ == '__main__':
    main()
