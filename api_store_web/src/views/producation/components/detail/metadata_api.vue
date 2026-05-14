<template>
  <div class="api-doc">
    <template v-if="data.protocolType === 1">
      <el-card class="section">
        <div class="doc-title">{{ data.apiName || 'MCP 服务文档' }}</div>
        <el-descriptions :column="1" class="desc">
          <el-descriptions-item label="协议">MCP (Model Context Protocol)</el-descriptions-item>
          <el-descriptions-item label="传输方式">SSE (Server-Sent Events)</el-descriptions-item>
          <el-descriptions-item label="Server URL">
            <div class="row">
              <span class="mono">{{ data.mcpServerUrl || '暂无' }}</span>
              <el-button text type="primary" @click="copy(data.mcpServerUrl)">复制</el-button>
            </div>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="section" v-if="data.mcpTools?.length">
        <div class="section-title">可用工具 ({{ data.mcpTools.length }})</div>
        <div v-for="(tool, idx) in data.mcpTools" :key="idx" class="mcp-tool-card">
          <div class="tool-name">{{ tool.name }}</div>
          <div class="tool-desc">{{ tool.description || '暂无描述' }}</div>
          <div v-if="tool.input_schema" class="tool-schema-section">
            <div class="schema-label">Input Schema</div>
            <pre class="schema-json">{{ JSON.stringify(tool.input_schema, null, 2) }}</pre>
          </div>
        </div>
      </el-card>

      <el-card class="section rich-section">
        <div class="section-title">服务详细描述</div>
        <div class="section-detail">
          <div class="rich-content" v-html="descriptionHtml" />
        </div>
      </el-card>
    </template>

    <template v-else>
      <el-card class="section">
        <div class="doc-title">{{ data.apiName || '接口文档' }}</div>
        <el-descriptions :column="1" class="desc">
          <el-descriptions-item label="接口地址">
            <div class="row">
              <span class="mono">{{ data.callUrl || '暂无' }}</span>
              <el-button text type="primary" @click="copy(data.callUrl)">复制</el-button>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="请求方式">{{ data.requestMethod || 'GET' }}</el-descriptions-item>
          <el-descriptions-item label="返回类型">{{ data.responseType || 'JSON' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="section">
        <div class="section-title">请求 Header</div>
        <div class="table-wrap">
          <el-table :data="data.parsedHeaders || []" border class="table">
            <el-table-column prop="name" label="名称" width="200" />
            <el-table-column prop="value" label="值" />
          </el-table>
        </div>
      </el-card>

      <el-card class="section">
        <div class="section-title">请求参数说明</div>
        <div class="table-wrap">
          <el-table :data="data.parsedParams || []" border class="table">
            <el-table-column prop="name" label="名称" width="160" />
            <el-table-column prop="required" label="必填" width="100" />
            <el-table-column prop="type" label="类型" width="130" />
            <el-table-column prop="desc" label="说明" />
          </el-table>
        </div>
      </el-card>

      <el-card class="section rich-section">
        <div class="section-title">接口详细描述</div>
        <div class="section-detail">
          <div class="rich-content" v-html="descriptionHtml" />
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { computed, defineProps } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  data: {
    type: Object,
    default: () => ({})
  }
})

const descriptionHtml = computed(() => {
  const html = props.data?.description
  if (!html) {
    return '<p>暂无描述</p>'
  }
  return html
})

const copy = async (text) => {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制接口地址')
  } catch (e) {
    ElMessage.success('复制成功')
  }
}
</script>

<style scoped>
.api-doc {
  max-width: 1000px;
  margin: 0 auto;
}

.section {
  background: #ffffff;
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
}

.doc-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #0f172a;
}

.section-detail {
  font-size: 14px;
  margin-bottom: 12px;
}

.desc :deep(.el-descriptions__label) {
  width: 120px;
  color: #606266;
}

.row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}

.table :deep(.el-table__header-wrapper th) {
  background-color: #f7f9fc;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
}

.table-wrap :deep(.el-table) {
  min-width: 720px;
}

.rich-section :deep(.el-card__body) {
  padding-top: 18px;
}

.rich-content {
  color: #334155;
  line-height: 1.9;
  font-size: 14px;
}

.rich-content :deep(h1),
.rich-content :deep(h2),
.rich-content :deep(h3),
.rich-content :deep(h4) {
  margin: 0 0 16px;
  color: #0f172a;
  line-height: 1.3;
}

.rich-content :deep(h3) {
  font-size: 22px;
}

.rich-content :deep(p) {
  margin: 0 0 14px;
}

.rich-content :deep(ul),
.rich-content :deep(ol) {
  margin: 0 0 14px;
  padding-left: 22px;
}

.rich-content :deep(li) {
  margin-bottom: 8px;
}

.rich-content :deep(blockquote) {
  margin: 0 0 16px;
  padding: 14px 18px;
  border-left: 4px solid #60a5fa;
  border-radius: 0 14px 14px 0;
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.9), rgba(248, 250, 252, 0.95));
  color: #1e3a8a;
}

.rich-content :deep(pre) {
  margin: 0 0 16px;
  padding: 16px 18px;
  border-radius: 16px;
  background: #0f172a;
  color: #e2e8f0;
  overflow-x: auto;
  font-size: 13px;
  line-height: 1.7;
}

.rich-content :deep(code) {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}

.rich-content :deep(a) {
  color: #2563eb;
  text-decoration: underline;
  word-break: break-all;
}

.rich-content :deep(figure) {
  margin: 0 0 16px;
}

.rich-content :deep(img) {
  display: block;
  max-width: 100%;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.rich-content :deep(figcaption) {
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.mcp-tool-card {
  padding: 16px;
  margin-bottom: 12px;
  border-radius: 12px;
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.95), rgba(255, 255, 255, 0.95));
  border: 1px solid rgba(226, 232, 240, 0.88);
}

.mcp-tool-card:last-child {
  margin-bottom: 0;
}

.tool-name {
  font-size: 16px;
  font-weight: 600;
  color: #0f172a;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}

.tool-desc {
  margin-top: 6px;
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
}

.schema-label {
  margin-top: 12px;
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.schema-json {
  margin-top: 6px;
  padding: 12px 14px;
  background: #0f172a;
  color: #e2e8f0;
  border-radius: 10px;
  font-size: 12px;
  line-height: 1.7;
  overflow-x: auto;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}

@media (max-width: 992px) {
  .api-doc {
    padding: 0 12px;
  }

  .doc-title {
    font-size: 17px;
  }

  .desc :deep(.el-descriptions__label) {
    width: 100px;
  }
}

@media (max-width: 768px) {
  .row {
    gap: 8px;
    flex-wrap: wrap;
  }

  .doc-title {
    font-size: 16px;
  }

  .section-title {
    font-size: 15px;
  }

  .table-wrap :deep(.el-table) {
    min-width: 560px;
  }
}

@media (max-width: 480px) {
  .doc-title {
    font-size: 15px;
  }

  .section-title {
    font-size: 14px;
  }

  .desc :deep(.el-descriptions__label) {
    width: auto;
  }

  .mono {
    word-break: break-all;
  }

  .table-wrap :deep(.el-table) {
    min-width: 480px;
  }

  .section :deep(.el-card__body) {
    padding: 12px;
  }
}
</style>
