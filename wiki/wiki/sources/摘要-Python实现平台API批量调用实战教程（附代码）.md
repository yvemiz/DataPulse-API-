---
title: "摘要-Python实现平台API批量调用实战教程（附代码）"
type: source
last_updated: 2026-05-04
sources: [api_forum_post:post-008-550e-41d4-a716-446655440008]
---

# Python 实现平台 API 批量调用实战教程

本教程分享如何用 Python 编写 API 批量调用脚本，支持多线程、失败重试和结果导出，适用于批量查询、批量推送等场景。附完整代码和注释，适合新手直接使用。

## 核心功能

- **多线程并发**：通过 `concurrent.futures.ThreadPoolExecutor` 实现并行请求，提升调用效率。
- **失败重试机制**：对失败的请求自动重试（默认 3 次），增加调用成功率。
- **结果导出**：支持将调用结果导出为 CSV 或 JSON 文件，便于后续分析。
- **错误处理**：捕获网络异常和 HTTP 错误，记录失败详情。

## 代码示例

```python
import requests
import csv
import json
from concurrent.futures import ThreadPoolExecutor, as_completed
from time import sleep

# 配置参数
API_URL = "https://api.example.com/endpoint"
HEADERS = {"Authorization": "Bearer YOUR_TOKEN"}
MAX_RETRIES = 3
THREAD_COUNT = 5

def call_api(payload):
    """单个 API 调用，带重试"""
    for attempt in range(MAX_RETRIES):
        try:
            response = requests.post(API_URL, json=payload, headers=HEADERS, timeout=10)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            if attempt == MAX_RETRIES - 1:
                return {"error": str(e), "payload": payload}
            sleep(1)  # 重试前等待
    return None

def batch_call(payloads):
    """批量调用，多线程并发"""
    results = []
    with ThreadPoolExecutor(max_workers=THREAD_COUNT) as executor:
        futures = {executor.submit(call_api, p): p for p in payloads}
        for future in as_completed(futures):
            result = future.result()
            results.append(result)
    return results

def export_results(results, filename="results.csv"):
    """导出结果为 CSV"""
    if not results:
        return
    keys = results[0].keys()
    with open(filename, "w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=keys)
        writer.writeheader()
        writer.writerows(results)

# 使用示例
if __name__ == "__main__":
    payloads = [{"id": i} for i in range(10)]  # 模拟请求数据
    results = batch_call(payloads)
    export_results(results)
    print("批量调用完成，结果已导出。")
```

## 使用说明

1. 替换 `API_URL` 和 `HEADERS` 为实际接口信息。
2. 修改 `payloads` 为需要批量调用的参数列表。
3. 根据需要调整 `THREAD_COUNT`（线程数）和 `MAX_RETRIES`（重试次数）。
4. 运行脚本，结果自动导出为 `results.csv`。

## 注意事项

- 避免线程数过大导致目标服务器压力过高，建议根据接口限制调整。
- 对于敏感 API，建议使用环境变量管理 Token，避免硬编码。
- 若需导出 JSON 格式，可修改 `export_results` 函数。

## 关联连接

- [[Python 并发编程]]
- [[RESTful API 调用]]
- [[数据导出格式]]
- [[错误处理与重试机制]]