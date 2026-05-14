<template>
  <div class="api-manage-page" v-loading="loading">
    <section class="hero-card">
      <div class="hero-copy">
        <button class="back-button" @click="goBack">返回个人中心</button>
        <span class="eyebrow">Creator Studio</span>
        <h1>管理你的 API</h1>
        <p>
          延续发布页的编辑方式，把基础信息、接入说明和场景内容整理清楚；保存后你可以继续上架、下架或重新提交审核。
        </p>
        <div class="hero-pills">
          <span>{{ publishStatusText }}</span>
          <span>{{ auditStatusText }}</span>
          <span>{{ form.protocolType === 1 ? 'MCP' : (form.requestMethod || 'GET') }}</span>
          <span>{{ priceDisplayText }}</span>
        </div>
      </div>
      <div class="hero-stats">
        <div class="stat-card">
          <strong>{{ tags.length }}</strong>
          <span>已添加标签</span>
        </div>
        <div class="stat-card">
          <strong>{{ requestParams.length }}</strong>
          <span>请求参数</span>
        </div>
        <div class="stat-card">
          <strong>{{ scenarios.length }}</strong>
          <span>应用场景</span>
        </div>
      </div>
    </section>

    <section class="workspace">
      <div class="workspace-main">
        <div class="panel-grid">
          <div class="editor-column">
            <el-alert
              v-if="currentAuditStatus === 2"
              type="warning"
              :closable="false"
              class="status-alert"
            >
              <template #title>
                当前 API 已被驳回。建议先根据审核意见修改内容，再点击“重新提交审核”。
              </template>
            </el-alert>

            <el-card shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>基础信息</h3>
                    <p>先让使用者快速理解这个接口是做什么的。</p>
                  </div>
                  <span class="section-badge">Step 1</span>
                </div>
              </template>

              <el-form label-position="top" class="publish-form">
                <div class="form-grid two-col">
                  <el-form-item label="API 名称">
                    <el-input v-model="form.apiName" placeholder="例如：天气查询 API" />
                  </el-form-item>
                  <el-form-item label="简短描述">
                    <el-input v-model="form.shortDesc" placeholder="用一句话说明接口价值" />
                  </el-form-item>
                </div>

                <div class="form-grid two-col">
                  <el-form-item label="所属分类 ID">
                    <el-input v-model="form.categoryId" placeholder="请输入分类 ID" />
                    <div class="field-tip">如果后续有分类下拉接口，这里可以直接替换成选择器。</div>
                  </el-form-item>
                  <el-form-item label="收费类型">
                    <el-segmented v-model="form.freeFlag" :options="freeFlagOptions" />
                  </el-form-item>
                </div>

                <div class="form-grid two-col">
                  <el-form-item label="价格">
                    <el-input-number
                      v-model="form.price"
                      class="full-width"
                      :min="0"
                      :precision="2"
                      :step="1"
                      :controls-position="'right'"
                      placeholder="请输入价格"
                    />
                    <div class="field-tip">免费 API 必须为 0，付费 API 必须大于 0。</div>
                  </el-form-item>
                  <div class="price-tip-card">
                    <span>当前价格展示</span>
                    <strong>{{ priceDisplayText }}</strong>
                    <p>{{ Number(form.freeFlag) === 1 ? '用户侧会展示为免费接口。' : '用户侧会展示为收费接口。' }}</p>
                  </div>
                </div>

                <el-form-item label="封面图片">
                  <el-input v-model="form.img" placeholder="请输入封面图片地址" />
                  <div class="field-tip">建议使用方形或横向图片，列表和详情页展示更协调。</div>
                </el-form-item>

                <el-form-item label="API 详细描述">
                  <div class="editor-shell">
                    <div class="editor-topbar">
                      <div class="editor-topbar-left">
                        <span class="editor-badge">Rich Text</span>
                        <span class="editor-helper">支持标题、链接、图片和代码块</span>
                      </div>
                      <div class="editor-topbar-right">
                        <span>{{ form.description.length }} 字</span>
                      </div>
                    </div>
                    <div class="editor-toolbar">
                      <div class="toolbar-group">
                        <el-button size="small" plain @click="formatRichText('bold')">加粗</el-button>
                        <el-button size="small" plain @click="formatRichText('italic')">斜体</el-button>
                        <el-button size="small" plain @click="formatRichText('underline')">下划线</el-button>
                      </div>
                      <div class="toolbar-group">
                        <el-button size="small" plain @click="applyBlock('h3')">标题</el-button>
                        <el-button size="small" plain @click="applyBlock('p')">正文</el-button>
                        <el-button size="small" plain @click="formatRichText('insertUnorderedList')">无序列表</el-button>
                        <el-button size="small" plain @click="formatRichText('insertOrderedList')">有序列表</el-button>
                      </div>
                      <div class="toolbar-group">
                        <el-button size="small" plain @click="insertLink">插入链接</el-button>
                        <el-button size="small" plain @click="insertImage">插入图片</el-button>
                        <el-button size="small" plain @click="insertCodeBlock">代码块</el-button>
                      </div>
                      <div class="toolbar-group">
                        <el-button size="small" plain @click="clearFormatting">清除当前格式</el-button>
                      </div>
                    </div>
                    <div class="editor-canvas">
                      <div
                        ref="descriptionEditorRef"
                        class="rich-editor"
                        contenteditable="true"
                        data-placeholder="介绍 API 能做什么、适合谁使用、接入亮点和使用建议"
                        @input="handleDescriptionInput"
                        @blur="syncDescriptionFromEditor"
                      />
                    </div>
                    <div class="editor-footer">
                      <span>提示：先选中文本再点“插入链接”可直接给选中内容加链接。</span>
                    </div>
                  </div>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card v-if="form.protocolType === 0" shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>接入信息</h3>
                    <p>把调用方式、返回格式和扩展信息补全清楚。</p>
                  </div>
                  <span class="section-badge">Step 2</span>
                </div>
              </template>

              <el-form label-position="top" class="publish-form">
                <div class="form-grid three-col">
                  <el-form-item label="调用地址">
                    <el-input v-model="form.callUrl" placeholder="https://api.example.com/v1/demo" />
                  </el-form-item>
                  <el-form-item label="请求方法">
                    <el-select v-model="form.requestMethod" placeholder="请选择请求方式">
                      <el-option label="GET" value="GET" />
                      <el-option label="POST" value="POST" />
                      <el-option label="PUT" value="PUT" />
                      <el-option label="DELETE" value="DELETE" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="响应类型">
                    <el-select v-model="form.responseType" placeholder="请选择响应类型">
                      <el-option label="JSON" value="JSON" />
                      <el-option label="XML" value="XML" />
                      <el-option label="TEXT" value="TEXT" />
                    </el-select>
                  </el-form-item>
                </div>

                <el-form-item label="扩展信息">
                  <el-input
                    v-model="form.extInfoText"
                    type="textarea"
                    :rows="3"
                    placeholder='例如：{"provider":"demo","version":"v2"}'
                  />
                  <div class="field-tip">这里通常用于补充提供方、版本号等扩展说明。</div>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card v-if="form.protocolType === 1" shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>MCP 接入信息</h3>
                    <p>配置 MCP Server 的连接地址和工具列表。</p>
                  </div>
                  <span class="section-badge">Step MCP</span>
                </div>
              </template>

              <el-form label-position="top" class="publish-form">
                <el-form-item label="MCP Server URL">
                  <el-input v-model="form.mcpServerUrl" placeholder="https://mcp.example.com/sse" />
                  <div class="field-tip">MCP Server 的 SSE 端点地址</div>
                </el-form-item>

                <el-form-item label="扩展信息">
                  <el-input
                    v-model="form.extInfoText"
                    type="textarea"
                    :rows="3"
                    placeholder='例如：{"provider":"demo","version":"v2"}'
                  />
                </el-form-item>
              </el-form>

              <div class="subsection" style="margin-top: 8px;">
                <div class="subsection-header">
                  <h4>MCP Tools</h4>
                  <el-button type="primary" plain size="small" @click="addMcpTool">新增 Tool</el-button>
                </div>
                <div class="stack-list compact">
                  <div v-for="(tool, index) in mcpTools" :key="index" class="dynamic-card soft">
                    <div class="dynamic-header">
                      <span>Tool {{ index + 1 }}</span>
                      <el-button type="danger" plain size="small" @click="removeMcpTool(index)">删除</el-button>
                    </div>
                    <div class="form-grid two-col">
                      <el-input v-model="tool.name" placeholder="Tool 名称" />
                      <el-input v-model="tool.description" placeholder="Tool 描述" />
                    </div>
                    <div class="form-grid single-col" style="margin-top: 8px;">
                      <el-input
                        v-model="tool.inputSchema"
                        type="textarea"
                        :rows="3"
                        placeholder='Input Schema (JSON)，例如：{"type":"object","properties":{"param1":{"type":"string"}}}' />
                    </div>
                  </div>
                </div>
              </div>
            </el-card>

            <el-card shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>应用场景</h3>
                    <p>用真实场景帮助使用者更快判断是否接入。</p>
                  </div>
                  <el-button type="primary" plain @click="addScenario">新增场景</el-button>
                </div>
              </template>

              <div class="stack-list">
                <div v-for="(scenario, index) in scenarios" :key="index" class="dynamic-card">
                  <div class="dynamic-header">
                    <span>场景 {{ index + 1 }}</span>
                    <el-button type="danger" plain size="small" @click="removeScenario(index)">删除</el-button>
                  </div>
                  <div class="form-grid two-col">
                    <el-input v-model="scenario.title" placeholder="例如：智能客服" />
                    <el-input v-model="scenario.description" placeholder="描述该场景下的使用价值" />
                  </div>
                </div>
              </div>
            </el-card>

            <el-card v-if="form.protocolType === 0" shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>请求头与参数</h3>
                    <p>建议把鉴权字段、必填项和示例值一次性补全。</p>
                  </div>
                  <span class="section-badge">Step 3</span>
                </div>
              </template>

              <div class="subsection">
                <div class="subsection-header">
                  <h4>请求头</h4>
                  <el-button type="primary" plain size="small" @click="addHeader">新增请求头</el-button>
                </div>
                <div class="stack-list compact">
                  <div v-for="(header, index) in requestHeaders" :key="index" class="dynamic-card soft">
                    <div class="dynamic-header">
                      <span>请求头 {{ index + 1 }}</span>
                      <el-button type="danger" plain size="small" @click="removeHeader(index)">删除</el-button>
                    </div>
                    <div class="form-grid two-col">
                      <el-input v-model="header.name" placeholder="Header 名称" />
                      <el-input v-model="header.value" placeholder="Header 值" />
                    </div>
                  </div>
                </div>
              </div>

              <div class="subsection">
                <div class="subsection-header">
                  <h4>请求参数</h4>
                  <el-button type="primary" plain size="small" @click="addParam">新增参数</el-button>
                </div>
                <div class="stack-list compact">
                  <div v-for="(param, index) in requestParams" :key="index" class="dynamic-card soft">
                    <div class="dynamic-header">
                      <span>参数 {{ index + 1 }}</span>
                      <el-button type="danger" plain size="small" @click="removeParam(index)">删除</el-button>
                    </div>
                    <div class="form-grid parameter-grid">
                      <el-input v-model="param.name" placeholder="参数名" />
                      <el-select v-model="param.type" placeholder="参数类型">
                        <el-option label="string" value="string" />
                        <el-option label="number" value="number" />
                        <el-option label="boolean" value="boolean" />
                        <el-option label="object" value="object" />
                        <el-option label="array" value="array" />
                      </el-select>
                      <el-input v-model="param.desc" placeholder="参数说明" />
                      <div class="checkbox-wrap">
                        <el-checkbox v-model="param.required">必填参数</el-checkbox>
                      </div>
                    </div>
                    <div class="form-grid single-col">
                      <el-input v-model="param.example" placeholder="示例值（可选）" />
                    </div>
                  </div>
                </div>
              </div>
            </el-card>

            <el-card shadow="never" class="editor-card">
              <template #header>
                <div class="section-heading">
                  <div>
                    <h3>标签与提交</h3>
                    <p>保存修改后，再根据状态选择上架或重新提交审核。</p>
                  </div>
                  <span class="section-badge">Final</span>
                </div>
              </template>

              <el-form label-position="top" class="publish-form">
                <el-form-item label="API 标签">
                  <div class="tags-box">
                    <el-tag
                      v-for="(tag, index) in tags"
                      :key="index"
                      closable
                      effect="light"
                      class="tag-chip"
                      @close="removeTag(index)"
                    >
                      {{ tag }}
                    </el-tag>
                    <el-input
                      v-model="newTag"
                      placeholder="输入标签后按回车"
                      @keydown.enter.prevent="addTag"
                      class="tag-input"
                    />
                  </div>
                </el-form-item>

                <div class="action-row">
                  <el-button size="large" class="ghost-btn" @click="goPreview">预览详情</el-button>
                  <el-button size="large" type="primary" class="primary-btn" :loading="saving" @click="handleEditSubmit">
                    保存修改
                  </el-button>
                </div>
              </el-form>
            </el-card>
          </div>

          <div class="preview-column">
            <el-card shadow="never" class="preview-card">
              <template #header>
                <div class="preview-heading">
                  <div>
                    <h3>管理面板</h3>
                    <p>这里保留管理页特有的审核与运营动作。</p>
                  </div>
                </div>
              </template>

              <div class="preview-stack">
                <div class="mini-stat-list">
                  <div v-for="item in stats" :key="item.label" class="mini-stat">
                    <strong>{{ item.value }}</strong>
                    <span>{{ item.label }}</span>
                  </div>
                </div>

                <div class="audit-box" :class="{ rejected: currentAuditStatus === 2 }">
                  <strong>{{ auditStatusText }}</strong>
                  <p>{{ form.auditOpinion || auditOpinionText }}</p>
                </div>

                <div class="action-tip">
                  <span>操作建议</span>
                  <p>{{ actionTip }}</p>
                </div>

                <div class="operation-list">
                  <button :disabled="operating" @click="handleShelfAction">{{ shelfActionText }}</button>
                  <button :disabled="operating" @click="goPreview">查看用户侧详情</button>
                  <button :disabled="operating || currentAuditStatus !== 2" @click="handleResubmit">
                    重新提交审核
                  </button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ApiDetail } from '@/http/data/producation'
import { offlineMyApi, onlineMyApi, resubmitMyApi, updateMyApi } from '@/http/data/usercenter'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const operating = ref(false)
const descriptionEditorRef = ref(null)
const currentStatus = ref(Number(route.query.status ?? 0))
const currentAuditStatus = ref(Number(route.query.auditStatus ?? 0))
const newTag = ref('')

const freeFlagOptions = [
  { label: '付费', value: 0 },
  { label: '免费', value: 1 }
]

const form = reactive({
  apiId: '',
  apiName: '',
  categoryId: '',
  img: '',
  description: '',
  shortDesc: '',
  callUrl: '',
  requestMethod: 'GET',
  responseType: 'JSON',
  freeFlag: 1,
  price: 0,
  protocolType: 0,
  mcpServerUrl: '',
  extInfoText: '',
  auditOpinion: '',
  callCount: 0,
  subscribeCount: 0,
  commentCount: 0,
  createTime: ''
})

const scenarios = ref([])
const requestHeaders = ref([])
const requestParams = ref([])
const tags = ref([])
const mcpTools = ref([])

const auditStatusText = computed(() => {
  const map = {
    0: '待审核',
    1: '审核通过',
    2: '审核驳回'
  }
  return map[currentAuditStatus.value] || '审核状态未知'
})

const publishStatusText = computed(() => {
  const map = {
    0: '待审核',
    1: '已上架',
    2: '已下架'
  }
  return map[currentStatus.value] || '发布状态未知'
})

const priceDisplayText = computed(() => {
  if (Number(form.freeFlag) === 1) return '免费'
  return `¥${Number(form.price || 0).toFixed(2)}`
})

const auditOpinionText = computed(() => {
  if (currentAuditStatus.value === 0) return '你的 API 正在等待审核，请留意后续状态变化。'
  if (currentAuditStatus.value === 1) return '该 API 已通过审核，可以继续维护信息并观察调用表现。'
  if (currentAuditStatus.value === 2) return '该 API 未通过审核，请根据审核意见修改后重新提交。'
  return '暂无审核意见。'
})

const shelfActionText = computed(() => {
  return currentStatus.value === 1 ? '下架 API' : '上架 API'
})

const stats = computed(() => [
  { label: '调用次数', value: form.callCount || 0 },
  { label: '订阅人数', value: form.subscribeCount || 0 },
  { label: '评论数量', value: form.commentCount || 0 },
  { label: '创建时间', value: form.createTime ? form.createTime.slice(0, 10) : '未知' }
])

const actionTip = computed(() => {
  if (currentAuditStatus.value === 2) {
    return '先保存本次修改，再点击“重新提交审核”，这样驳回内容和新内容会一起进入下一轮审核。'
  }
  if (currentStatus.value === 1) {
    return '当前 API 正在对外展示，修改后建议保存一次，再确认是否需要继续保持上架状态。'
  }
  return '如果内容已经完善，可以先保存修改，再根据需要执行上架或等待审核。'
})

const parseJsonArray = (value, fallback = []) => {
  if (!value) return fallback
  if (Array.isArray(value)) return value
  if (typeof value === 'string') {
    try {
      const parsed = JSON.parse(value)
      return Array.isArray(parsed) ? parsed : fallback
    } catch (error) {
      return fallback
    }
  }
  return fallback
}

const parseJsonObject = (value, fallback = {}) => {
  if (!value) return fallback
  if (typeof value === 'object' && !Array.isArray(value)) return value
  if (typeof value === 'string') {
    try {
      const parsed = JSON.parse(value)
      return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : fallback
    } catch (error) {
      return fallback
    }
  }
  return fallback
}

const stringifyJson = (value, fallback) => {
  try {
    return JSON.stringify(value)
  } catch (error) {
    return fallback
  }
}

const tryParseJson = (str) => {
  if (!str) return {}
  try {
    return JSON.parse(str)
  } catch (e) {
    return {}
  }
}

const addMcpTool = () => {
  mcpTools.value.push({ name: '', description: '', inputSchema: '' })
}

const removeMcpTool = (index) => {
  mcpTools.value.splice(index, 1)
}

const focusDescriptionEditor = () => {
  descriptionEditorRef.value?.focus()
}

const syncDescriptionFromEditor = () => {
  form.description = descriptionEditorRef.value?.innerHTML || ''
}

const handleDescriptionInput = () => {
  syncDescriptionFromEditor()
}

const formatRichText = (command, value = null) => {
  focusDescriptionEditor()
  document.execCommand(command, false, value)
  syncDescriptionFromEditor()
}

const applyBlock = (tag) => {
  focusDescriptionEditor()
  document.execCommand('formatBlock', false, tag)
  syncDescriptionFromEditor()
}

const insertHtmlAtCursor = (html) => {
  focusDescriptionEditor()
  document.execCommand('insertHTML', false, html)
  syncDescriptionFromEditor()
}

const escapeHtml = (text) => {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

const insertLink = () => {
  const url = window.prompt('请输入链接地址，例如 https://example.com')
  if (!url) return

  focusDescriptionEditor()
  const selectedText = window.getSelection?.()?.toString()?.trim()
  const linkText = selectedText || url
  const html = `<a href="${url}" target="_blank" rel="noopener noreferrer">${linkText}</a>`
  document.execCommand('insertHTML', false, html)
  syncDescriptionFromEditor()
}

const insertImage = () => {
  const url = window.prompt('请输入图片地址，例如 https://example.com/demo.png')
  if (!url) return

  const altText = window.prompt('请输入图片说明（可选）', 'API 示例图') || ''
  const safeUrl = url.replace(/"/g, '&quot;')
  const safeAlt = altText.replace(/"/g, '&quot;')
  insertHtmlAtCursor(`<figure><img src="${safeUrl}" alt="${safeAlt}" /><figcaption>${safeAlt}</figcaption></figure><p><br></p>`)
}

const insertCodeBlock = () => {
  focusDescriptionEditor()
  const selectedText = window.getSelection?.()?.toString() || ''
  const codeText = selectedText ? escapeHtml(selectedText) : '// 在这里输入示例代码'
  insertHtmlAtCursor(`<pre><code>${codeText}</code></pre><p><br></p>`)
}

const clearFormatting = () => {
  focusDescriptionEditor()
  document.execCommand('removeFormat')
  syncDescriptionFromEditor()
}

const normalizeParam = (item = {}) => ({
  name: item.name || item.paramName || '',
  type: item.type || item.dataType || 'string',
  desc: item.desc || item.description || '',
  required:
    item.required === true ||
    item.required === 'true' ||
    item.required === 1 ||
    item.required === '1' ||
    item.required === '是',
  example: item.example || ''
})

const normalizeScenario = (item = {}) => ({
  title: item.title || item.name || '',
  description: item.description || item.desc || ''
})

const normalizeHeaderList = (value) => {
  const parsed = parseJsonObject(value, null)
  if (parsed) {
    return Object.keys(parsed).map((key) => ({
      name: key,
      value: parsed[key]
    }))
  }

  const arr = parseJsonArray(value, [])
  return arr.map((item) => ({
    name: item.name || item.key || '',
    value: item.value || ''
  }))
}

const addScenario = () => {
  scenarios.value.push({ title: '', description: '' })
}

const removeScenario = (index) => {
  scenarios.value.splice(index, 1)
}

const addHeader = () => {
  requestHeaders.value.push({ name: '', value: '' })
}

const removeHeader = (index) => {
  requestHeaders.value.splice(index, 1)
}

const addParam = () => {
  requestParams.value.push({
    name: '',
    type: 'string',
    desc: '',
    required: false,
    example: ''
  })
}

const removeParam = (index) => {
  requestParams.value.splice(index, 1)
}

const addTag = () => {
  const value = newTag.value.trim()
  if (!value) return
  if (!tags.value.includes(value)) tags.value.push(value)
  newTag.value = ''
}

const removeTag = (index) => {
  tags.value.splice(index, 1)
}

const buildPayload = () => {
  const payload = {
    apiId: form.apiId,
    apiName: form.apiName,
    categoryId: form.categoryId,
    img: form.img,
    description: form.description,
    shortDesc: form.shortDesc,
    scenarios: stringifyJson(
      scenarios.value.map((item) => ({
        title: item.title,
        description: item.description
      })),
      '[]'
    ),
    tags: stringifyJson(tags.value, '[]'),
    freeFlag: Number(form.freeFlag),
    price: Number(form.freeFlag) === 1 ? 0 : Number(form.price),
    protocolType: Number(form.protocolType)
  }

  if (Number(form.protocolType) === 1) {
    payload.callUrl = ''
    payload.requestMethod = ''
    payload.responseType = ''
    payload.requestHeaders = '{}'
    payload.requestParams = '[]'
    payload.params = '[]'
    payload.extInfo = stringifyJson({
      mcpServerUrl: form.mcpServerUrl,
      mcpTools: mcpTools.value.filter(t => t.name).map(t => ({
        name: t.name,
        description: t.description,
        input_schema: tryParseJson(t.inputSchema)
      }))
    }, '{}')
  } else {
    payload.callUrl = form.callUrl
    payload.requestMethod = form.requestMethod
    payload.responseType = form.responseType
    payload.requestHeaders = stringifyJson(
      requestHeaders.value.reduce((acc, item) => {
        if (item.name) acc[item.name] = item.value
        return acc
      }, {}),
      '{}'
    )
    payload.requestParams = stringifyJson(
      requestParams.value.map((item) => ({
        name: item.name,
        type: item.type,
        required: item.required,
        desc: item.desc,
        example: item.example
      })),
      '[]'
    )
    payload.params = stringifyJson(
      requestParams.value.map((item) => ({
        name: item.name,
        type: item.type,
        required: item.required,
        desc: item.desc,
        example: item.example
      })),
      '[]'
    )
    payload.extInfo = form.extInfoText || '{}'
  }

  return payload
}

const loadDetail = async () => {
  const apiId = route.params.id
  if (!apiId) return

  loading.value = true
  try {
    const res = await ApiDetail({ apiId })
    if (res && res.code === 200 && res.data) {
      const data = res.data
      form.apiId = apiId
      form.apiName = data.apiName || ''
      form.categoryId = data.categoryId || ''
      form.img = data.img || data.cover || ''
      form.description = data.description || ''
      form.shortDesc = data.shortDesc || ''
      form.callUrl = data.callUrl || ''
      form.requestMethod = data.requestMethod || 'GET'
      form.responseType = data.responseType || 'JSON'
      form.freeFlag = Number(data.freeFlag ?? 1)
      form.price = Number(data.price ?? 0)
      form.protocolType = Number(data.protocolType ?? 0)
      form.extInfoText = typeof data.extInfo === 'string' ? data.extInfo : stringifyJson(data.extInfo || {}, '{}')
      form.auditOpinion = data.auditOpinion || ''
      form.callCount = data.callCount || 0
      form.subscribeCount = data.subscribeCount || 0
      form.commentCount = data.commentCount || 0
      form.createTime = data.createTime || ''

      scenarios.value = parseJsonArray(data.scenarios, []).map(normalizeScenario)
      requestHeaders.value = normalizeHeaderList(data.requestHeaders)
      requestParams.value = parseJsonArray(data.requestParams || data.params, []).map(normalizeParam)
      tags.value = Array.isArray(data.parsedTags)
        ? data.parsedTags.filter(Boolean)
        : parseJsonArray(data.tags, []).filter(Boolean)
      mcpTools.value = []

      if (form.protocolType === 1 && data.extInfo) {
        try {
          const ext = typeof data.extInfo === 'string' ? JSON.parse(data.extInfo) : data.extInfo
          form.mcpServerUrl = ext.mcpServerUrl || ''
          mcpTools.value = Array.isArray(ext.mcpTools) ? ext.mcpTools.map(t => ({
            name: t.name || '',
            description: t.description || '',
            inputSchema: t.input_schema ? JSON.stringify(t.input_schema) : ''
          })) : []
        } catch (e) {
          form.mcpServerUrl = ''
          mcpTools.value = []
        }
      }

      if (!scenarios.value.length) addScenario()
      if (!requestHeaders.value.length) addHeader()
      if (!requestParams.value.length) addParam()
    } else {
      ElMessage.warning(res?.msg || '获取 API 详情失败')
    }
  } catch (error) {
    console.error('获取 API 管理详情失败:', error)
    ElMessage.error('获取 API 详情失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/My')
}

const goPreview = () => {
  router.push(`/Producation/${route.params.id}`)
}

const validatePrice = () => {
  if (Number(form.freeFlag) === 1 && Number(form.price) !== 0) {
    ElMessage.error('免费 API 的价格必须为 0')
    return false
  }
  if (Number(form.freeFlag) === 0 && Number(form.price) <= 0) {
    ElMessage.error('付费 API 的价格必须大于 0')
    return false
  }
  return true
}

const handleEditSubmit = async () => {
  if (!form.apiId) return
  if (!validatePrice()) return
  saving.value = true
  try {
    const res = await updateMyApi(buildPayload())
    if (res && res.code === 200) {
      ElMessage.success('API 信息已更新，当前不会自动重新提交审核')
      await loadDetail()
    } else {
      ElMessage.error(res?.msg || '保存失败')
    }
  } catch (error) {
    console.error('更新 API 失败:', error)
    ElMessage.error('保存失败，请稍后再试')
  } finally {
    saving.value = false
  }
}

const handleShelfAction = async () => {
  if (!form.apiId) return
  operating.value = true
  try {
    const action = currentStatus.value === 1 ? offlineMyApi : onlineMyApi
    const res = await action({ apiId: form.apiId })
    if (res && res.code === 200) {
      currentStatus.value = currentStatus.value === 1 ? 2 : 1
      ElMessage.success(currentStatus.value === 1 ? 'API 已上架' : 'API 已下架')
    } else {
      ElMessage.error(res?.msg || '操作失败')
    }
  } catch (error) {
    console.error('更新 API 上下架状态失败:', error)
    ElMessage.error('操作失败，请稍后再试')
  } finally {
    operating.value = false
  }
}

const handleResubmit = async () => {
  if (!form.apiId) return
  if (!validatePrice()) return
  operating.value = true
  try {
    const updateRes = await updateMyApi(buildPayload())
    if (!(updateRes && updateRes.code === 200)) {
      ElMessage.error(updateRes?.msg || '保存修改失败，无法重新提交')
      return
    }

    const res = await resubmitMyApi({ apiId: form.apiId })
    if (res && res.code === 200) {
      currentStatus.value = 0
      currentAuditStatus.value = 0
      form.auditOpinion = ''
      ElMessage.success('已重新提交审核，当前状态已重置为待审核')
    } else {
      ElMessage.error(res?.msg || '重新提交失败')
    }
  } catch (error) {
    console.error('重新提交审核失败:', error)
    ElMessage.error('重新提交失败，请稍后再试')
  } finally {
    operating.value = false
  }
}

onMounted(() => {
  loadDetail()
})

watch(
  () => form.description,
  async (value) => {
    await nextTick()
    if (!descriptionEditorRef.value) return
    if (descriptionEditorRef.value.innerHTML !== value) {
      descriptionEditorRef.value.innerHTML = value || ''
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.api-manage-page {
  --bg-soft: linear-gradient(145deg, #f8fafc 0%, #ffffff 48%, #f3f7ff 100%);
  --line-soft: #e8edf5;
  --text-main: #1f2937;
  --text-sub: #6b7280;
  --brand: #2563eb;

  max-width: 1200px;
  margin: 90px auto 0;
  padding: 24px;
  min-height: calc(100vh - 140px);
  background: var(--bg-soft);
  border: 1px solid var(--line-soft);
  border-radius: 24px;
  box-shadow: 0 18px 50px rgba(25, 34, 56, 0.08);
}

.hero-card {
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  gap: 24px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.back-button {
  appearance: none;
  padding: 7px 12px;
  margin-bottom: 14px;
  color: #334155;
  font-size: 13px;
  font-weight: 500;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
  cursor: pointer;
}

.eyebrow {
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--brand);
  font-weight: 700;
}

.hero-copy {
  max-width: 680px;
}

.hero-copy h1 {
  margin: 4px 0 6px;
  font-size: 28px;
  line-height: 1.25;
  color: var(--text-main);
}

.hero-copy p {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-sub);
}

.hero-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.hero-pills span {
  padding: 6px 12px;
  font-size: 13px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  min-width: 320px;
}

.stat-card {
  padding: 16px;
  background: #ffffff;
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.12);
}

.stat-card strong {
  display: block;
  font-size: 22px;
  line-height: 1.2;
  color: var(--text-main);
}

.stat-card span {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.4;
  color: var(--text-sub);
}

.workspace {
  margin-top: 16px;
}

.panel-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 16px;
}

.editor-column,
.preview-column,
.preview-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-alert {
  border-radius: 16px;
}

.editor-card,
.preview-card {
  border-radius: 18px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
}

.editor-card :deep(.el-card__header),
.preview-card :deep(.el-card__header) {
  border-bottom: 1px solid #eef2f7;
  padding: 18px 20px;
}

.editor-card :deep(.el-card__body),
.preview-card :deep(.el-card__body) {
  padding: 20px;
}

.section-heading,
.preview-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.section-heading h3,
.preview-heading h3,
.subsection-header h4 {
  margin: 0;
  font-size: 18px;
  line-height: 1.4;
  color: var(--text-main);
}

.section-heading p,
.preview-heading p,
.field-tip {
  margin: 4px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #7a8699;
}

.full-width {
  width: 100%;
}

.price-tip-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 14px 16px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.06), rgba(14, 165, 233, 0.08));
  border: 1px solid rgba(191, 208, 242, 0.9);
}

.price-tip-card span {
  font-size: 12px;
  font-weight: 700;
  color: #2563eb;
}

.price-tip-card strong {
  margin-top: 6px;
  font-size: 24px;
  line-height: 1.2;
  color: #0f172a;
}

.price-tip-card p {
  margin: 8px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #64748b;
}

.section-badge {
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
  color: var(--brand);
  background: #eff6ff;
  border-radius: 999px;
}

.publish-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--text-main);
}

.form-grid {
  display: grid;
  gap: 12px;
}

.form-grid.two-col {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.form-grid.three-col {
  grid-template-columns: 1.5fr 1fr 1fr;
}

.form-grid.single-col {
  grid-template-columns: 1fr;
}

.parameter-grid {
  grid-template-columns: 1fr 1fr 1.2fr auto;
}

.publish-form :deep(.el-input__wrapper),
.publish-form :deep(.el-textarea__inner),
.publish-form :deep(.el-select__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #d9e1ef inset;
}

.publish-form :deep(.el-input__wrapper:hover),
.publish-form :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #c8d4ea inset;
}

.publish-form :deep(.el-textarea__inner:focus),
.publish-form :deep(.el-input__wrapper.is-focus),
.publish-form :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25) inset;
}

.editor-shell {
  overflow: hidden;
  border: 1px solid #dfe7f3;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfdff, #f6f9ff);
}

.editor-topbar {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border-bottom: 1px solid #e8eef7;
}

.editor-topbar-left,
.editor-topbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 12px 14px;
  border-bottom: 1px solid #e8eef7;
  background: rgba(255, 255, 255, 0.75);
}

.toolbar-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.editor-badge {
  padding: 4px 10px;
  font-size: 12px;
  font-weight: 600;
  color: var(--brand);
  background: rgba(37, 99, 235, 0.1);
  border-radius: 999px;
}

.editor-helper {
  font-size: 12px;
  color: #64748b;
}

.editor-canvas {
  padding: 14px;
}

.rich-editor {
  min-height: 260px;
  padding: 16px;
  border-radius: 14px;
  background: #ffffff;
  border: 1px solid #dfe7f3;
  color: #334155;
  line-height: 1.85;
  font-size: 14px;
  outline: none;
}

.rich-editor:empty::before {
  content: attr(data-placeholder);
  color: #94a3b8;
}

.rich-editor :deep(h1),
.rich-editor :deep(h2),
.rich-editor :deep(h3),
.rich-editor :deep(h4) {
  margin: 0 0 16px;
  color: #0f172a;
  line-height: 1.3;
}

.rich-editor :deep(h3) {
  font-size: 22px;
}

.rich-editor :deep(p) {
  margin: 0 0 14px;
}

.rich-editor :deep(ul),
.rich-editor :deep(ol) {
  margin: 0 0 14px;
  padding-left: 22px;
}

.rich-editor :deep(li) {
  margin-bottom: 8px;
}

.rich-editor :deep(blockquote) {
  margin: 0 0 16px;
  padding: 14px 18px;
  border-left: 4px solid #60a5fa;
  border-radius: 0 14px 14px 0;
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.9), rgba(248, 250, 252, 0.95));
  color: #1e3a8a;
}

.rich-editor :deep(pre) {
  margin: 0 0 16px;
  padding: 16px 18px;
  border-radius: 16px;
  background: #0f172a;
  color: #e2e8f0;
  overflow-x: auto;
  font-size: 13px;
  line-height: 1.7;
}

.rich-editor :deep(a) {
  color: #2563eb;
  text-decoration: underline;
  word-break: break-all;
}

.rich-editor :deep(img) {
  display: block;
  max-width: 100%;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.rich-editor :deep(figcaption) {
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.editor-footer {
  padding: 0 14px 14px;
  font-size: 12px;
  line-height: 1.6;
  color: #64748b;
}

.subsection + .subsection {
  margin-top: 24px;
}

.subsection-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.stack-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stack-list.compact {
  gap: 10px;
}

.dynamic-card {
  padding: 14px;
  border: 1px solid #dfe7f3;
  border-radius: 16px;
  background: linear-gradient(180deg, #fbfdff, #f6f9ff);
}

.dynamic-card.soft {
  background: #fbfcfe;
}

.dynamic-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-main);
}

.checkbox-wrap {
  display: flex;
  align-items: center;
  min-height: 40px;
}

.tags-box {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  min-height: 52px;
  padding: 12px;
  background: linear-gradient(180deg, #fbfdff, #f6f9ff);
  border: 1px solid #dfe7f3;
  border-radius: 16px;
}

.tag-chip {
  margin-right: 0;
}

.tag-input {
  min-width: 220px;
  flex: 1;
}

.action-row {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.ghost-btn,
.primary-btn {
  min-width: 132px;
}

.mini-stat-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.mini-stat {
  padding: 14px;
  background: #f8fbff;
  border: 1px solid #e7edf6;
  border-radius: 14px;
}

.mini-stat strong {
  display: block;
  font-size: 18px;
  line-height: 1.3;
  color: var(--text-main);
}

.mini-stat span {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
}

.audit-box {
  padding: 14px;
  background: #f8fbff;
  border: 1px solid #e7edf6;
  border-radius: 14px;
}

.audit-box.rejected {
  background: #fff7f7;
  border-color: #ffd9d9;
}

.audit-box strong {
  display: block;
  font-size: 15px;
  line-height: 1.4;
  color: var(--text-main);
}

.audit-box p {
  margin: 6px 0 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-sub);
}

.action-tip {
  padding: 14px;
  border-radius: 14px;
  background: #f9fbff;
  border: 1px solid #e6edf8;
}

.action-tip span {
  display: block;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
}

.action-tip p {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.65;
  color: #475569;
}

.operation-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.operation-list button,
.back-button:hover {
  transition: all 0.2s ease;
}

.operation-list button {
  appearance: none;
  width: 100%;
  padding: 10px 12px;
  color: #334155;
  font-size: 13px;
  font-weight: 500;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 12px;
  cursor: pointer;
}

.operation-list button:hover,
.back-button:hover {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
}

.operation-list button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

@media (max-width: 960px) {
  .hero-card,
  .panel-grid,
  .form-grid.two-col,
  .form-grid.three-col,
  .parameter-grid,
  .mini-stat-list {
    grid-template-columns: 1fr;
  }

  .hero-card {
    flex-direction: column;
  }

  .hero-stats {
    grid-template-columns: 1fr;
    min-width: 0;
  }
}

@media (max-width: 640px) {
  .api-manage-page {
    margin-top: 78px;
    padding: 16px 12px 24px;
    border-radius: 18px;
  }

  .hero-card,
  .editor-card,
  .preview-card,
  .side-card {
    border-radius: 18px;
  }

  .hero-card,
  .editor-card :deep(.el-card__body),
  .preview-card :deep(.el-card__body),
  .side-card :deep(.el-card__body) {
    padding: 16px;
  }

  .hero-copy h1 {
    font-size: 24px;
  }

  .section-heading,
  .subsection-header,
  .dynamic-header,
  .action-row {
    align-items: stretch;
    flex-direction: column;
  }

  .action-row .el-button,
  .ghost-btn,
  .primary-btn {
    width: 100%;
    min-width: 0;
  }

  .tag-input {
    min-width: 0;
    width: 100%;
  }
}

@media (max-width: 480px) {
  .api-manage-page {
    margin-top: 74px;
    padding: 12px 8px 20px;
  }

  .toolbar-group,
  .tags-box {
    align-items: stretch;
    flex-direction: column;
  }

  .toolbar-group .el-button,
  .tag-chip {
    width: 100%;
  }

  .rich-editor {
    min-height: 240px;
    padding: 14px;
  }
}
</style>
