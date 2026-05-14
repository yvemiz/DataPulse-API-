---
title: "摘要-新手求教：API调用的token怎么获取和刷新？"
type: source
last_updated: 2026-05-04
sources: [api_forum_post:post-001-550e-41d4-a716-446655440001]
---

# API Token 获取与刷新指南

## 核心概念

API Token 是调用平台接口时用于身份鉴权的凭证。获取和刷新 Token 是使用 [[API接口]] 的基础操作。

## 获取 Token

1. **登录平台**：首先需要拥有平台账号并登录开发者控制台或用户中心。
2. **创建应用**：在开发者设置中创建一个应用，获取 `client_id` 和 `client_secret`（或类似密钥对）。
3. **调用获取接口**：使用 `POST` 请求向认证端点（如 `/oauth/token`）发送以下参数：
   - `grant_type`：通常为 `client_credentials` 或 `password`
   - `client_id`：应用ID
   - `client_secret`：应用密钥
   - 其他必要参数（如用户名密码等）
4. **返回结果**：成功后会返回 `access_token`（访问令牌）和 `refresh_token`（刷新令牌）。

## 刷新 Token

Token 通常有有效期（如1小时或24小时），过期后需要刷新：

1. **自动刷新机制**：
   - 在代码中捕获 `401 Unauthorized` 错误
   - 使用存储的 `refresh_token` 调用刷新接口（如 `/oauth/refresh`）
   - 参数：`grant_type=refresh_token` 和 `refresh_token` 值
   - 获取新的 `access_token` 和 `refresh_token`

2. **实现示例**（伪代码）：
   ```
   if response.status == 401:
       new_token = refresh_api(refresh_token)
       save_token(new_token)
       retry_original_request()
   ```

3. **注意事项**：
   - 刷新令牌本身也可能过期，需重新获取
   - 建议将 Token 存储在安全位置（如环境变量或加密存储）
   - 设置定时任务或拦截器实现自动刷新

## 常见问题

- **找不到获取入口**：通常在平台开发者文档的“认证”或“API密钥”部分
- **Token 泄露风险**：不要在前端代码中硬编码 Token，使用后端代理
- **多环境管理**：为开发、测试、生产环境分别创建应用和 Token

## 关联连接

- [[API鉴权机制]]
- [[OAuth2.0协议]]
- [[开发者控制台使用指南]]
- [[错误码处理]]