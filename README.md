# DataPulse — API 市场系统

基于 **Spring Boot 3 + Vue 3 + Uni-app** 的 API 市场平台，支持 API 接口的浏览、调用、订阅、开发者入驻及 AI 智能问答功能。

## 项目架构

```
project/
├── api_store_web/              # 用户前端（Vue 3 + Element Plus）
├── snowy/                      # 后端服务（Spring Boot 3 + MyBatis-Plus）
├── snowy-mobile/               # 移动端（Uni-app）
└── wiki/                       # AI 知识库（Python + LangChain）
```

## 模块说明

### 后端 — snowy/

- **技术栈**：Spring Boot 3.5、Java 17、MyBatis-Plus、Druid、Sa-Token、Redis、Knife4j
- **Maven 多模块结构**：common（公共工具）、plugin-auth（认证）、plugin-biz（业务）、plugin-client（C端）、plugin-sys（系统管理）等
- **API 文档**：Knife4j Swagger UI
- **构建运行**：
  ```bash
  cd snowy
  mvn clean package -DskipTests
  java -jar snowy-web-app/target/snowy-web-app.jar
  ```

### 用户前端 — api_store_web/

- **技术栈**：Vue 3、Vite 7、Element Plus、Pinia、Vue Router、Axios
- **页面**：API 市场、API 详情/调试、用户注册登录、消息中心、论坛、开发者中心
- **构建运行**：
  ```bash
  cd api_store_web
  npm install
  npm run dev
  ```

### 移动端 — snowy-mobile/

- **技术栈**：Uni-app（Vue 3）、支持 H5 / Android / iOS / 微信小程序
- **功能**：API 市场浏览、论坛、消息通知、个人中心
- **运行**：使用 HBuilderX 导入运行

### AI 知识库 — wiki/

- **技术栈**：Python、LangChain、DeepSeek API、PyMySQL
- **功能**：知识库构建（ingest）、AI 问答（agent）、知识库健康检查（lint）
- **运行**：
  ```bash
  cd wiki
  pip install -r requirements.txt
  python scripts/ingest.py    # 构建知识库
  python scripts/agent.py     # 启动 AI 问答
  ```

## 环境要求

| 依赖 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 18+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| Python | 3.10+ |

## 快速启动

> 以下为开发环境启动步骤，生产环境部署请参考 `部署文档.md`。

### 1. 初始化数据库

```sql
-- 创建数据库
CREATE DATABASE api_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 导入建表和数据（如提供 sql 文件）
source api_store.sql;
```

### 2. 启动后端

```bash
cd snowy
mvn clean package -DskipTests
java -jar snowy-web-app/target/snowy-web-app.jar
```

访问 API 文档：`http://localhost:82/doc.html`

### 3. 启动前端

```bash
cd api_store_web
npm install
npm run dev
```

访问地址：`http://localhost:5173`

### 4. 配置文件说明

各模块的配置文件均放置在对应模块的资源目录下，请根据运行环境修改数据库连接等配置：

- **后端配置**：`snowy/snowy-web-app/src/main/resources/application.properties`
- **生产配置**：`snowy/snowy-web-app/src/main/resources/application-prod.yml`
- **移动端配置**：`snowy-mobile/env.js` 和 `snowy-mobile/config.js`
- **知识库配置**：`wiki/.env`


## 5.线上地址
### web端：http://39.106.213.204/
### app下载：http://39.106.213.204/api_store.apk
