"""LLM wrapper for DeepSeek using langchain.

Uses langchain_openai.ChatOpenAI since DeepSeek is OpenAI-compatible.
"""

import json
import re
import sys
from datetime import datetime

from langchain_openai import ChatOpenAI
from langchain_core.messages import HumanMessage, SystemMessage

from . import config


def sanitize_text(text: str) -> str:
    """Remove surrogate characters that cause UTF-8 encoding errors."""
    return re.sub(r'[\ud800-\udfff]', '', text)


def _build_llm(temperature: float = 0.3, max_tokens: int = 4096):
    """Create a configured DeepSeek LLM instance."""
    return ChatOpenAI(
        model=config.DEEPSEEK_MODEL,
        api_key=config.DEEPSEEK_API_KEY,
        base_url=config.DEEPSEEK_BASE_URL,
        temperature=temperature,
        max_tokens=max_tokens,
        timeout=30,
    )


def chat(system_prompt: str, user_prompt: str,
         temperature: float = 0.3, max_tokens: int = 4096) -> str:
    """Call DeepSeek chat completion and return the response text."""
    llm = _build_llm(temperature=temperature, max_tokens=max_tokens)
    messages = [
        SystemMessage(content=sanitize_text(system_prompt)),
        HumanMessage(content=sanitize_text(user_prompt)),
    ]
    try:
        response = llm.invoke(messages)
        return sanitize_text(response.content)
    except Exception as e:
        print(f"[ERROR] DeepSeek API call failed: {e}", file=sys.stderr)
        raise


def safe_chat(system_prompt: str, user_prompt: str,
              temperature: float = 0.3, max_tokens: int = 4096) -> dict:
    """Safe version that returns a dict instead of raising."""
    try:
        text = chat(system_prompt, user_prompt, temperature, max_tokens)
        return {"status": "success", "content": text}
    except Exception as e:
        return {"status": "error", "error": str(e), "content": ""}


def chat_json(system_prompt: str, user_prompt: str,
              temperature: float = 0.1, max_tokens: int = 4096) -> dict:
    """Call LLM and parse response as JSON."""
    llm = _build_llm(temperature=temperature, max_tokens=max_tokens)
    messages = [
        SystemMessage(content=sanitize_text(system_prompt + "\nRespond in JSON format only.")),
        HumanMessage(content=sanitize_text(user_prompt)),
    ]
    try:
        response = llm.invoke(messages)
        text = response.content.strip()
        # Strip markdown code fence if present
        if text.startswith("```"):
            lines = text.split("\n")
            text = "\n".join(lines[1:-1] if lines[-1].startswith("```") else lines[1:])
        return json.loads(text)
    except Exception as e:
        print(f"[ERROR] DeepSeek JSON call failed: {e}", file=sys.stderr)
        return {"status": "error", "error": str(e)}
