<template>
  <div class="publish-page">
    <section class="hero-card">
      <div class="hero-copy">
        <span class="eyebrow">Creator Studio</span>
        <h1>发布你的 API 与社区内容</h1>
        <p>
          把接口说明、调用信息和使用场景整理成清晰的展示页，也可以同步发布论坛帖子，和更多开发者建立连接。
        </p>
        <div class="hero-pills">
          <span>结构化表单</span>
          <span>即时预览</span>
          <span>移动端友好</span>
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
        <el-tabs v-model="activeTab" class="publish-tabs" stretch>
          <el-tab-pane label="API 发布" name="api">
            <div class="panel-grid">
              <div class="editor-column">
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

                  <el-form :model="apiForm" label-position="top" class="publish-form">
                    <div class="form-grid two-col">
                      <el-form-item :label="apiForm.protocolType === 1 ? 'MCP 名称' : 'API 名称'">
                        <el-input v-model="apiForm.apiName" :placeholder="apiForm.protocolType === 1 ? '例如：天气查询 MCP 服务' : '例如：天气查询 API'" />
                      </el-form-item>
                      <el-form-item :label="apiForm.protocolType === 1 ? 'MCP 简介' : '简短描述'">
                        <el-input v-model="apiForm.shortDesc" placeholder="用一句话说明接口价值" />
                      </el-form-item>
                    </div>

                    <el-form-item label="协议类型">
                      <el-radio-group v-model="apiForm.protocolType">
                        <el-radio :value="0">REST API</el-radio>
                        <el-radio :value="1">MCP Server</el-radio>
                      </el-radio-group>
                    </el-form-item>

                    <div class="form-grid two-col">
                      <el-form-item :label="apiForm.protocolType === 1 ? '所属分类' : '所属分类'">
                        <el-select v-model="apiForm.categoryId" :placeholder="apiForm.protocolType === 1 ? 'MCP 服务（已锁定）' : '请选择 API 分类'">
                          <el-option
                            v-for="item in effectiveCategoryOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="收费类型">
                        <el-segmented
                          v-model="apiForm.freeFlag"
                          :options="freeFlagOptions" />
                      </el-form-item>
                    </div>

                    <div class="form-grid two-col">
                      <el-form-item label="价格">
                        <el-input-number
                          v-model="apiForm.price"
                          class="full-width"
                          :min="0"
                          :precision="2"
                          :step="1"
                          :controls-position="'right'"
                          placeholder="请输入价格" />
                        <div class="field-tip">
                          免费 API 价格必须为 0；付费 API 价格必须大于 0。
                        </div>
                      </el-form-item>
                      <div class="price-preview-card">
                        <span class="price-preview-label">当前价格展示</span>
                        <strong>{{ apiPriceLabel }}</strong>
                        <p>{{ apiForm.freeFlag === 1 ? '用户侧会显示为免费接口。' : '用户侧会显示为收费接口。' }}</p>
                      </div>
                    </div>

                    <el-form-item label="封面图片">
                      <el-upload
                        class="upload-panel"
                        action="#"
                        :auto-upload="false"
                        :on-change="handleImageUpload"
                        :file-list="fileList"
                        list-type="picture-card">
                        <div class="upload-trigger">
                          <div class="upload-icon">+</div>
                          <span>上传封面</span>
                        </div>
                      </el-upload>
                      <div class="field-tip">建议上传方形或横向封面图，页面展示更协调。</div>
                    </el-form-item>

                    <el-form-item :label="apiForm.protocolType === 1 ? 'MCP 详细描述' : 'API 详细描述'">
                      <div class="editor-shell">
                        <div class="editor-topbar">
                          <div class="editor-topbar-left">
                            <span class="editor-badge">Rich Text</span>
                            <span class="editor-helper">支持标题、链接、图片和代码块</span>
                          </div>
                          <div class="editor-topbar-right">
                            <span>{{ descriptionWordCount }} 字</span>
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
                            @blur="syncDescriptionFromEditor" />
                        </div>

                        <div class="editor-footer">
                          <span>提示：先选中文本再点“插入链接”可直接给选中内容加链接。</span>
                          <span>支持基础文档排版，右侧预览和详情页会按同样格式展示。</span>
                        </div>
                      </div>
                    </el-form-item>
                  </el-form>
                </el-card>

                <el-card v-if="apiForm.protocolType === 0" shadow="never" class="editor-card">
                  <template #header>
                    <div class="section-heading">
                      <div>
                        <h3>接入信息</h3>
                        <p>把调用方式、返回格式和请求头说明完整。</p>
                      </div>
                      <span class="section-badge">Step 2</span>
                    </div>
                  </template>

                  <el-form :model="apiForm" label-position="top" class="publish-form">
                    <div class="form-grid three-col">
                      <el-form-item label="调用地址">
                        <el-input v-model="apiForm.callUrl" placeholder="https://api.example.com/v1/demo" />
                      </el-form-item>
                      <el-form-item label="请求方法">
                        <el-select v-model="apiForm.requestMethod" placeholder="请选择请求方式">
                          <el-option label="GET" value="GET" />
                          <el-option label="POST" value="POST" />
                          <el-option label="PUT" value="PUT" />
                          <el-option label="DELETE" value="DELETE" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="响应类型">
                        <el-select v-model="apiForm.responseType" placeholder="请选择响应类型">
                          <el-option label="JSON" value="JSON" />
                          <el-option label="XML" value="XML" />
                          <el-option label="TEXT" value="TEXT" />
                        </el-select>
                      </el-form-item>
                    </div>

                    <el-form-item label="扩展信息">
                      <el-input
                        v-model="apiForm.extInfo"
                        placeholder="例如：提供方、版本号或来源说明（可选）" />
                    </el-form-item>
                  </el-form>
                </el-card>

                <el-card v-if="apiForm.protocolType === 1" shadow="never" class="editor-card">
                  <template #header>
                    <div class="section-heading">
                      <div>
                        <h3>MCP 接入信息</h3>
                        <p>配置 MCP Server 的连接地址和暴露的工具列表。</p>
                      </div>
                      <span class="section-badge">Step MCP</span>
                    </div>
                  </template>

                  <el-form :model="apiForm" label-position="top" class="publish-form">
                    <el-form-item label="MCP Server URL">
                      <el-input v-model="apiForm.mcpServerUrl" placeholder="https://mcp.example.com/sse" />
                      <div class="field-tip">MCP Server 的 SSE 端点地址</div>
                    </el-form-item>

                    <el-form-item label="扩展信息">
                      <el-input
                        v-model="apiForm.extInfo"
                        placeholder="例如：提供方、版本号或来源说明（可选）" />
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
                        <el-input
                          v-model="scenario.description"
                          placeholder="描述该场景下的使用价值" />
                      </div>
                    </div>
                  </div>
                </el-card>

                <el-card v-if="apiForm.protocolType === 0" shadow="never" class="editor-card">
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
                        <p>给接口打上标签，方便后续检索和推荐。</p>
                      </div>
                      <span class="section-badge">Final</span>
                    </div>
                  </template>

                  <el-form label-position="top" class="publish-form">
                    <el-form-item :label="apiForm.protocolType === 1 ? 'MCP 标签' : 'API 标签'">
                      <div class="tags-box">
                        <el-tag
                          v-for="(tag, index) in tags"
                          :key="index"
                          closable
                          effect="light"
                          class="tag-chip"
                          @close="removeTag(index)">
                          {{ tag }}
                        </el-tag>
                        <el-input
                          v-model="newTag"
                          placeholder="输入标签后按回车"
                          @keydown.enter.prevent="addTag"
                          class="tag-input" />
                      </div>
                    </el-form-item>

                    <div class="action-row">
                      <el-button size="large" class="ghost-btn" @click="resetApiForm">重置内容</el-button>
                      <el-button size="large" type="primary" class="primary-btn" :loading="publishLoading" @click="handleApiPublish">
                        发布 API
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
                        <h3>发布预览</h3>
                        <p>你填写的内容会以更接近用户视角的方式展示。</p>
                      </div>
                    </div>
                  </template>

                  <div class="preview-cover" :style="{ backgroundImage: previewCoverStyle }">
                    <div class="preview-overlay">
                      <span class="preview-method">{{ apiForm.protocolType === 1 ? 'MCP' : apiForm.requestMethod }}</span>
                      <span class="preview-price">{{ apiPriceLabel }}</span>
                      <h4>{{ apiForm.apiName || '你的 API 标题将显示在这里' }}</h4>
                      <p>{{ apiForm.shortDesc || '简短描述会帮助用户快速理解接口用途。' }}</p>
                    </div>
                  </div>

                  <div v-if="apiForm.protocolType === 1" class="preview-block">
                    <div class="preview-label">MCP Server URL</div>
                    <div class="preview-value mono">{{ apiForm.mcpServerUrl || '尚未填写 Server URL' }}</div>
                  </div>
                  <div v-else class="preview-block">
                    <div class="preview-label">调用地址</div>
                    <div class="preview-value mono">{{ apiForm.callUrl || '尚未填写调用地址' }}</div>
                  </div>

                  <div class="preview-block">
                    <div class="preview-label">接口亮点</div>
                    <div class="mini-list">
                      <span v-if="apiForm.protocolType === 1">{{ mcpTools.filter(t => t.name).length }} 个 Tools</span>
                      <span v-else>{{ apiForm.responseType }} 响应</span>
                      <span>{{ requestParams.length }} 个参数</span>
                      <span>{{ scenarios.length }} 个场景</span>
                    </div>
                  </div>

                  <div class="preview-block">
                    <div class="preview-label">标签</div>
                    <div class="preview-tags">
                      <span v-for="(tag, index) in tags" :key="index">{{ tag }}</span>
                      <span v-if="!tags.length" class="placeholder-tag">标签会显示在这里</span>
                    </div>
                  </div>

                  <div class="preview-block">
                    <div class="preview-label">描述片段</div>
                    <div class="preview-description rich-preview" v-html="apiDescriptionPreview" />
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="论坛发布" name="forum">
            <div class="forum-layout">
              <el-card shadow="never" class="editor-card">
                <template #header>
                  <div class="section-heading">
                    <div>
                      <h3>发一篇帖子</h3>
                      <p>可以用来分享接口经验、接入心得或者向社区提问。</p>
                    </div>
                    <span class="section-badge">Community</span>
                  </div>
                </template>

                <el-form :model="forumForm" label-position="top" class="publish-form">
                  <div class="form-grid two-col">
                    <el-form-item label="帖子分类">
                      <el-select v-model="forumForm.categoryId" placeholder="请选择论坛分类">
                        <el-option
                          v-for="item in forumCategoryOptions"
                          :key="item.value"
                          :label="item.label"
                          :value="item.value" />
                      </el-select>
                    </el-form-item>

                    <el-form-item label="帖子封面图">
                      <el-upload
                        class="upload-panel"
                        action="#"
                        :auto-upload="false"
                        :on-change="handleForumImageUpload"
                        :file-list="forumFileList"
                        list-type="picture-card">
                        <div class="upload-trigger">
                          <div class="upload-icon">+</div>
                          <span>上传封面</span>
                        </div>
                      </el-upload>
                    </el-form-item>
                  </div>

                  <el-form-item label="帖子标题">
                    <el-input v-model="forumForm.title" placeholder="写一个清晰明确的标题" />
                  </el-form-item>

                  <el-form-item label="帖子简介">
                    <el-input
                      v-model="forumForm.postIntro"
                      type="textarea"
                      placeholder="用 1-2 句话概括帖子想讨论的问题或分享的重点"
                      :rows="3" />
                  </el-form-item>

                  <el-form-item label="帖子内容">
                    <el-input
                      v-model="forumForm.content"
                      type="textarea"
                      placeholder="补充背景、问题、经验或解决方案，让帖子更有讨论价值"
                      :rows="10" />
                  </el-form-item>

                  <el-form-item label="帖子标签">
                    <div class="tags-box">
                      <el-tag
                        v-for="(tag, index) in forumTags"
                        :key="tag"
                        closable
                        effect="light"
                        class="tag-chip"
                        @close="removeForumTag(index)">
                        {{ tag }}
                      </el-tag>
                      <el-input
                        v-model="newForumTag"
                        placeholder="输入帖子标签后按回车"
                        @keydown.enter.prevent="addForumTag"
                        class="tag-input" />
                    </div>
                  </el-form-item>

                  <div class="action-row">
                    <el-button size="large" class="ghost-btn" @click="resetForumForm">清空内容</el-button>
                    <el-button size="large" type="primary" class="primary-btn" :loading="forumPublishLoading" @click="handleForumPublish">
                      发布帖子
                    </el-button>
                  </div>
                </el-form>
              </el-card>

              <el-card shadow="never" class="forum-preview">
                <template #header>
                  <div class="preview-heading">
                    <div>
                      <h3>帖子预览</h3>
                      <p>更直观地检查标题、内容节奏和标签表达。</p>
                    </div>
                  </div>
                </template>

                <div class="forum-post-card">
                  <div class="forum-avatar">F</div>
                  <div class="forum-post-main">
                    <img v-if="forumForm.postImg" :src="forumForm.postImg" alt="forum cover" class="forum-cover" />
                    <h4>{{ forumForm.title || '帖子标题会显示在这里' }}</h4>
                    <p class="forum-intro">{{ forumForm.postIntro || '帖子简介会显示在这里，帮助用户快速理解话题。' }}</p>
                    <p>{{ forumForm.content || '帖子内容预览区，适合提前检查语气、层次和信息完整度。' }}</p>
                    <div class="forum-tag-list">
                      <span v-if="selectedForumCategoryLabel">{{ selectedForumCategoryLabel }}</span>
                      <span v-for="tag in forumTagsPreview" :key="tag">{{ tag }}</span>
                      <span v-if="!forumTagsPreview.length" class="placeholder-tag">帖子标签预览</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ApiCreateAndSubmit, sortPage } from '@/http/data/producation'
import { ApiForumCategoryList, forumCreateAndSubmit } from '@/http/data/forum'

const activeTab = ref('api')

const createApiForm = () => ({
  apiName: '',
  categoryId: '',
  img: '',
  description: '',
  shortDesc: '',
  freeFlag: 1,
  price: 0,
  protocolType: 0,
  callUrl: '',
  requestMethod: 'POST',
  responseType: 'JSON',
  requestParams: '',
  requestHeaders: '',
  tags: '',
  scenarios: '',
  extInfo: '',
  mcpServerUrl: '',
  mcpTools: []
})

const createForumForm = () => ({
  categoryId: '',
  title: '',
  postImg: '',
  postIntro: '',
  content: '',
  tags: ''
})

const apiForm = ref(createApiForm())
const forumForm = ref(createForumForm())

const fileList = ref([])
const forumFileList = ref([])
const descriptionEditorRef = ref(null)
const categoryOptions = ref([])
const forumCategoryOptions = ref([])
const publishLoading = ref(false)
const forumPublishLoading = ref(false)
const scenarios = ref([{ title: '', description: '' }])
const requestHeaders = ref([{ name: '', value: '' }])
const requestParams = ref([{ name: '', type: 'string', required: false, desc: '', example: '' }])
const tags = ref([])
const newTag = ref('')
const forumTags = ref([])
const newForumTag = ref('')
const mcpTools = ref([])

const forumTagsPreview = computed(() => forumTags.value)

const selectedForumCategoryLabel = computed(() =>
  forumCategoryOptions.value.find((item) => item.value === forumForm.value.categoryId)?.label || ''
)

const freeFlagOptions = [
  { label: '免费', value: 1 },
  { label: '付费', value: 0 }
]

const effectiveCategoryOptions = computed(() => {
  if (Number(apiForm.value.protocolType) === 1) {
    return categoryOptions.value.filter(item => item.label === 'MCP 服务')
  }
  return categoryOptions.value
})

const apiPriceLabel = computed(() => {
  if (Number(apiForm.value.freeFlag) === 1) return '免费'
  const price = Number(apiForm.value.price || 0)
  return `¥${price.toFixed(2)}`
})

const descriptionWordCount = computed(() => {
  return (apiForm.value.description || '')
    .replace(/<[^>]*>/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .length
})

const apiDescriptionPreview = computed(() => {
  if (isRichTextEmpty(apiForm.value.description)) {
    return '<p>详细描述可以写接口能力、适用对象、稳定性、使用建议等。</p>'
  }
  return apiForm.value.description
})

const previewCoverStyle = computed(() => {
  const image = apiForm.value.img
  if (image) {
    return `linear-gradient(135deg, rgba(15, 23, 42, 0.25), rgba(37, 99, 235, 0.2)), url(${image})`
  }

  return 'linear-gradient(135deg, #2563eb 0%, #4f46e5 50%, #0ea5e9 100%)'
})

const handleImageUpload = (file) => {
  if (file?.raw) {
    apiForm.value.img = URL.createObjectURL(file.raw)
  }
  fileList.value = [file]
  ElMessage.success('图片已选择，可继续完善发布信息')
}

const handleForumImageUpload = (file) => {
  if (file?.raw) {
    forumForm.value.postImg = URL.createObjectURL(file.raw)
  }
  forumFileList.value = [file]
  ElMessage.success('帖子封面已选择，可继续完善发布信息')
}

const loadCategoryOptions = async () => {
  try {
    const res = await sortPage()
    const rawList = Array.isArray(res) ? res : res?.data || []
    categoryOptions.value = rawList
      .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
      .map((item) => ({
        label: item.label,
        value: item.categoryId
      }))
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.warning('分类加载失败，请稍后重试')
  }
}

const loadForumCategoryOptions = async () => {
  try {
    const res = await ApiForumCategoryList()
    const rawList = Array.isArray(res) ? res : res?.data || []
    forumCategoryOptions.value = rawList
      .sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0))
      .map((item) => ({
        label: item.categoryName,
        value: item.categoryId
      }))
  } catch (error) {
    console.error('加载论坛分类失败:', error)
    ElMessage.warning('论坛分类加载失败，请稍后重试')
  }
}

const focusDescriptionEditor = () => {
  descriptionEditorRef.value?.focus()
}

const syncDescriptionFromEditor = () => {
  apiForm.value.description = descriptionEditorRef.value?.innerHTML || ''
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
  if (selectedText) {
    document.execCommand('createLink', false, url)
  } else {
    const html = `<a href="${url}" target="_blank" rel="noopener noreferrer">${url}</a>`
    document.execCommand('insertHTML', false, html)
  }
  syncDescriptionFromEditor()
}

const insertImage = () => {
  const url = window.prompt('请输入图片地址，例如 https://example.com/demo.png')
  if (!url) return

  const altText = window.prompt('请输入图片说明（可选）', 'API 示例图') || ''
  const safeUrl = url.replace(/"/g, '&quot;')
  const safeAlt = altText.replace(/"/g, '&quot;')
  const captionHtml = safeAlt ? `<figcaption>${safeAlt}</figcaption>` : ''

  insertHtmlAtCursor(
    `<figure class="editor-image"><img src="${safeUrl}" alt="${safeAlt}" />${captionHtml}</figure><p><br></p>`
  )
}

const insertCodeBlock = () => {
  focusDescriptionEditor()
  const selectedText = window.getSelection?.()?.toString() || ''
  const codeText = selectedText ? escapeHtml(selectedText) : '// 在这里输入示例代码'
  insertHtmlAtCursor(`<pre><code>${codeText}</code></pre><p><br></p>`)
}

const unwrapElement = (element) => {
  const parent = element.parentNode
  if (!parent) return

  while (element.firstChild) {
    parent.insertBefore(element.firstChild, element)
  }
  parent.removeChild(element)
}

const sanitizeInlineMarkup = (html) => {
  const container = document.createElement('div')
  container.innerHTML = html

  container.querySelectorAll('strong,b,em,i,u,span,font,mark,small,sub,sup,a,code').forEach(unwrapElement)
  container.querySelectorAll('*').forEach((node) => {
    node.removeAttribute('style')
    node.removeAttribute('class')
    if (node.tagName !== 'IMG') {
      node.removeAttribute('target')
      node.removeAttribute('rel')
      node.removeAttribute('href')
    }
  })

  return container.innerHTML
}

const getClosestBlock = (node, editor) => {
  let current = node?.nodeType === Node.TEXT_NODE ? node.parentNode : node
  while (current && current !== editor) {
    if (current.nodeType === Node.ELEMENT_NODE && /^(P|H1|H2|H3|H4|H5|H6|BLOCKQUOTE|PRE|UL|OL)$/i.test(current.tagName)) {
      return current
    }
    current = current.parentNode
  }
  return null
}

const collectSelectedBlocks = (editor, range) => {
  const blocks = []
  const walker = document.createTreeWalker(editor, NodeFilter.SHOW_ELEMENT, {
    acceptNode(node) {
      if (!/^(P|H1|H2|H3|H4|H5|H6|BLOCKQUOTE|PRE|UL|OL)$/i.test(node.tagName)) {
        return NodeFilter.FILTER_SKIP
      }
      try {
        return range.intersectsNode(node) ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_SKIP
      } catch (error) {
        return NodeFilter.FILTER_SKIP
      }
    }
  })

  while (walker.nextNode()) {
    blocks.push(walker.currentNode)
  }

  return blocks
}

const rangeFullyCoversNode = (range, node) => {
  if (!node) return false
  const nodeRange = document.createRange()
  nodeRange.selectNodeContents(node)

  const startsBeforeOrAt = range.compareBoundaryPoints(Range.START_TO_START, nodeRange) <= 0
  const endsAfterOrAt = range.compareBoundaryPoints(Range.END_TO_END, nodeRange) >= 0

  return startsBeforeOrAt && endsAfterOrAt
}

const resetBlockFormatting = (block) => {
  if (!block || !block.parentNode) return

  if (block.tagName === 'UL' || block.tagName === 'OL') {
    const fragment = document.createDocumentFragment()
    Array.from(block.children).forEach((item) => {
      const paragraph = document.createElement('p')
      paragraph.innerHTML = sanitizeInlineMarkup(item.innerHTML) || '<br>'
      fragment.appendChild(paragraph)
    })
    block.replaceWith(fragment)
    return
  }

  const paragraph = document.createElement('p')
  if (block.tagName === 'PRE') {
    paragraph.textContent = block.textContent || ''
  } else {
    paragraph.innerHTML = sanitizeInlineMarkup(block.innerHTML) || '<br>'
  }

  if (block.tagName === 'P') {
    block.innerHTML = paragraph.innerHTML
    return
  }

  block.replaceWith(paragraph)
}

const clearFormatting = () => {
  const editor = descriptionEditorRef.value
  const selection = window.getSelection()

  if (!(editor && selection && selection.rangeCount > 0)) {
    return
  }

  focusDescriptionEditor()
  const range = selection.getRangeAt(0)
  if (!editor.contains(range.commonAncestorContainer)) {
    return
  }

  document.execCommand('removeFormat')
  document.execCommand('unlink')

  if (range.collapsed) {
    const currentBlock = getClosestBlock(range.startContainer, editor)
    if (currentBlock) {
      resetBlockFormatting(currentBlock)
    }
    syncDescriptionFromEditor()
    return
  }

  const blocks = collectSelectedBlocks(editor, range)
  const normalizedBlocks = [...new Set(blocks)].filter((block) => rangeFullyCoversNode(range, block))

  normalizedBlocks.forEach(resetBlockFormatting)
  syncDescriptionFromEditor()
}

const addScenario = () => {
  scenarios.value.push({ title: '', description: '' })
}

const removeScenario = (index) => {
  if (scenarios.value.length > 1) {
    scenarios.value.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个应用场景')
  }
}

const addHeader = () => {
  requestHeaders.value.push({ name: '', value: '' })
}

const removeHeader = (index) => {
  if (requestHeaders.value.length > 1) {
    requestHeaders.value.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个请求头')
  }
}

const addParam = () => {
  requestParams.value.push({ name: '', type: 'string', required: false, desc: '', example: '' })
}

const removeParam = (index) => {
  if (requestParams.value.length > 1) {
    requestParams.value.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个请求参数')
  }
}

const addMcpTool = () => {
  mcpTools.value.push({ name: '', description: '', inputSchema: '' })
}

const removeMcpTool = (index) => {
  mcpTools.value.splice(index, 1)
}

const addTag = () => {
  const value = newTag.value.trim()
  if (!value) {
    return
  }

  if (tags.value.includes(value)) {
    ElMessage.warning('该标签已存在')
    return
  }

  tags.value.push(value)
  newTag.value = ''
}

const removeTag = (index) => {
  tags.value.splice(index, 1)
}

const addForumTag = () => {
  const value = newForumTag.value.trim()
  if (!value) {
    return
  }

  if (forumTags.value.includes(value)) {
    ElMessage.warning('该帖子标签已存在')
    return
  }

  forumTags.value.push(value)
  forumForm.value.tags = forumTags.value.join(',')
  newForumTag.value = ''
}

const removeForumTag = (index) => {
  forumTags.value.splice(index, 1)
  forumForm.value.tags = forumTags.value.join(',')
}

const isRichTextEmpty = (html) => {
  if (!html) return true
  const plainText = html
    .replace(/<br\s*\/?>/gi, '')
    .replace(/&nbsp;/gi, ' ')
    .replace(/<[^>]*>/g, '')
    .trim()

  return plainText.length === 0
}

const tryParseJson = (str) => {
  if (!str) return {}
  try {
    return JSON.parse(str)
  } catch (e) {
    return {}
  }
}

const resetApiForm = () => {
  apiForm.value = createApiForm()
  fileList.value = []
  scenarios.value = [{ title: '', description: '' }]
  requestHeaders.value = [{ name: '', value: '' }]
  requestParams.value = [{ name: '', type: 'string', required: false, desc: '', example: '' }]
  tags.value = []
  newTag.value = ''
  mcpTools.value = []
}

const resetForumForm = () => {
  forumForm.value = createForumForm()
  forumFileList.value = []
  forumTags.value = []
  newForumTag.value = ''
}

const handleApiPublish = async () => {
  if (!apiForm.value.apiName) {
    ElMessage.error('请输入 API 名称')
    return
  }
  if (!apiForm.value.categoryId) {
    ElMessage.error('请选择 API 分类')
    return
  }
  if (isRichTextEmpty(apiForm.value.description)) {
    ElMessage.error('请输入 API 描述')
    return
  }
  if (Number(apiForm.value.protocolType) === 0 && !apiForm.value.callUrl) {
    ElMessage.error('请输入 API 调用地址')
    return
  }
  if (Number(apiForm.value.protocolType) === 1 && !apiForm.value.mcpServerUrl) {
    ElMessage.error('请输入 MCP Server URL')
    return
  }
  if (Number(apiForm.value.freeFlag) === 1 && Number(apiForm.value.price) !== 0) {
    ElMessage.error('免费 API 的价格必须为 0')
    return
  }
  if (Number(apiForm.value.freeFlag) === 0 && Number(apiForm.value.price) <= 0) {
    ElMessage.error('付费 API 的价格必须大于 0')
    return
  }

  const validScenarios = scenarios.value.filter((item) => item.title && item.description)
  const scenarioText = validScenarios.length
    ? JSON.stringify(validScenarios)
    : ''

  const validHeaders = requestHeaders.value.filter((item) => item.name && item.value)
  const headersObj = {}
  validHeaders.forEach((item) => {
    headersObj[item.name] = item.value
  })
  const headerText = validHeaders.length ? JSON.stringify(headersObj) : ''

  const validParams = requestParams.value.filter((item) => item.name)
  const paramsText = validParams.length
    ? JSON.stringify(validParams.map((item) => ({
      name: item.name,
      type: item.type,
      required: item.required,
      desc: item.desc,
      example: item.example
    })))
    : ''

  if (!tags.value.length) {
    ElMessage.error('请至少添加一个标签')
    return
  }
  const isMcp = Number(apiForm.value.protocolType) === 1

  const payload = {
    apiName: apiForm.value.apiName,
    categoryId: apiForm.value.categoryId,
    description: apiForm.value.description,
    shortDesc: apiForm.value.shortDesc,
    img: apiForm.value.img,
    scenarios: scenarioText,
    tags: JSON.stringify(tags.value),
    freeFlag: apiForm.value.freeFlag,
    price: Number(apiForm.value.freeFlag) === 1 ? 0 : Number(apiForm.value.price),
    protocolType: isMcp ? 1 : 0
  }

  if (isMcp) {
    payload.callUrl = ''
    payload.requestMethod = ''
    payload.responseType = ''
    payload.requestHeaders = ''
    payload.requestParams = ''
    payload.params = ''
    payload.extInfo = JSON.stringify({
      mcpServerUrl: apiForm.value.mcpServerUrl,
      mcpTools: mcpTools.value.filter(t => t.name).map(t => ({
        name: t.name,
        description: t.description,
        input_schema: t.inputSchema ? tryParseJson(t.inputSchema) : {}
      }))
    })
  } else {
    payload.callUrl = apiForm.value.callUrl
    payload.requestMethod = apiForm.value.requestMethod
    payload.responseType = apiForm.value.responseType
    payload.requestHeaders = headerText
    payload.requestParams = paramsText
    payload.params = paramsText
    payload.extInfo = apiForm.value.extInfo ? JSON.stringify({ provider: apiForm.value.extInfo }) : ''
  }

  publishLoading.value = true
  try {
    const res = await ApiCreateAndSubmit(payload)
    if (res?.code !== 200) {
      ElMessage.error(res?.msg || '发布失败')
      return
    }

    const auditStatusTextMap = {
      0: '待审核',
      1: '已通过',
      2: '已驳回'
    }
    const auditStatusText = auditStatusTextMap[res.data?.auditStatus] ?? '未知状态'
    ElMessage.success(`发布成功，当前状态：${auditStatusText}`)
    resetApiForm()
  } catch (error) {
    console.error('发布 API 失败:', error)
    ElMessage.error(error?.response?.data?.msg || error?.message || '发布失败，请稍后重试')
  } finally {
    publishLoading.value = false
  }
}

const handleForumPublish = async () => {
  if (!forumForm.value.categoryId) {
    ElMessage.error('请选择帖子分类')
    return
  }
  if (!forumForm.value.title) {
    ElMessage.error('请输入帖子标题')
    return
  }
  if (!forumForm.value.content) {
    ElMessage.error('请输入帖子内容')
    return
  }

  const payload = {
    categoryId: forumForm.value.categoryId,
    title: forumForm.value.title,
    postImg: forumForm.value.postImg,
    postIntro: forumForm.value.postIntro,
    content: forumForm.value.content
  }

  forumPublishLoading.value = true
  try {
    const res = await forumCreateAndSubmit(payload)
    if (res?.code !== 200) {
      ElMessage.error(res?.msg || '帖子发布失败')
      return
    }

    const auditStatusTextMap = {
      0: '待审核',
      1: '已通过',
      2: '已驳回'
    }
    const auditStatusText = auditStatusTextMap[res.data?.auditStatus] ?? '未知状态'
    ElMessage.success(`帖子已提交，当前状态：${auditStatusText}`)
    resetForumForm()
  } catch (error) {
    console.error('帖子发布失败:', error)
    ElMessage.error(error?.response?.data?.msg || error?.message || '帖子发布失败，请稍后重试')
  } finally {
    forumPublishLoading.value = false
  }
}

watch(
  () => apiForm.value.description,
  async (value) => {
    await nextTick()
    if (!descriptionEditorRef.value) return

    if (descriptionEditorRef.value.innerHTML !== value) {
      descriptionEditorRef.value.innerHTML = value || ''
    }
  },
  { immediate: true }
)

watch(
  () => apiForm.value.protocolType,
  (val) => {
    if (Number(val) === 1) {
      const mcpCat = categoryOptions.value.find(item => item.label === 'MCP 服务')
      if (mcpCat) {
        apiForm.value.categoryId = mcpCat.value
      }
    }
  }
)

onMounted(() => {
  loadCategoryOptions()
  loadForumCategoryOptions()
})
</script>

<style scoped>
.publish-page {
  max-width: 1320px;
  margin: 88px auto 36px;
  padding: 0 20px 32px;
  color: #0f172a;
}

.hero-card {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(280px, 0.8fr);
  gap: 24px;
  padding: 34px 32px;
  margin-bottom: 24px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(96, 165, 250, 0.3), transparent 32%),
    radial-gradient(circle at bottom left, rgba(14, 165, 233, 0.22), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(239, 246, 255, 0.94));
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.hero-card::after {
  content: '';
  position: absolute;
  width: 220px;
  height: 220px;
  right: -60px;
  top: -60px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.18), transparent 70%);
}

.hero-copy {
  position: relative;
  z-index: 1;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero-copy h1 {
  margin: 16px 0 12px;
  font-size: clamp(30px, 4vw, 44px);
  line-height: 1.1;
  color: #0f172a;
}

.hero-copy p {
  max-width: 680px;
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #475569;
}

.hero-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}

.hero-pills span {
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.18);
  color: #334155;
  font-size: 13px;
}

.hero-stats {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

.stat-card {
  padding: 18px 20px;
  border-radius: 22px;
  background: rgba(15, 23, 42, 0.84);
  color: #f8fafc;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.16);
}

.stat-card strong {
  display: block;
  font-size: 30px;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-card span {
  font-size: 13px;
  color: rgba(226, 232, 240, 0.86);
}

.workspace-main {
  padding: 2px;
}

.publish-tabs {
  --el-fill-color-blank: transparent;
}

.publish-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.publish-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.publish-tabs :deep(.el-tabs__item) {
  height: 44px;
  border-radius: 999px;
  color: #475569;
  font-weight: 600;
}

.publish-tabs :deep(.el-tabs__item.is-active) {
  color: #2563eb;
}

.publish-tabs :deep(.el-tabs__active-bar) {
  height: 100%;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.1);
  z-index: -1;
}

.panel-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(320px, 0.75fr);
  gap: 22px;
  align-items: start;
}

.editor-column,
.preview-column {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.editor-card,
.preview-card,
.forum-preview {
  border: none;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.08);
}

.editor-card :deep(.el-card__header),
.preview-card :deep(.el-card__header),
.forum-preview :deep(.el-card__header) {
  padding: 22px 24px 0;
  border-bottom: none;
}

.editor-card :deep(.el-card__body),
.preview-card :deep(.el-card__body),
.forum-preview :deep(.el-card__body) {
  padding: 22px 24px 24px;
}

.section-heading,
.preview-heading,
.subsection-header,
.dynamic-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.section-heading h3,
.preview-heading h3 {
  margin: 0;
  font-size: 18px;
  color: #0f172a;
}

.section-heading p,
.preview-heading p {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.6;
  color: #64748b;
}

.section-badge {
  flex-shrink: 0;
  padding: 7px 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #dbeafe, #e0f2fe);
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 700;
}

.publish-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.publish-form :deep(.el-form-item__label) {
  padding-bottom: 8px;
  color: #334155;
  font-weight: 600;
}

.publish-form :deep(.el-input__wrapper),
.publish-form :deep(.el-textarea__inner),
.publish-form :deep(.el-select__wrapper) {
  border-radius: 16px;
  box-shadow: 0 0 0 1px rgba(148, 163, 184, 0.18) inset;
}

.publish-form :deep(.el-textarea__inner) {
  min-height: 120px;
}

.form-grid {
  display: grid;
  gap: 16px;
}

.two-col {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.three-col {
  grid-template-columns: 2fr 1fr 1fr;
}

.parameter-grid {
  grid-template-columns: 1.3fr 1fr 1.2fr 0.9fr;
  align-items: center;
}

.field-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
}

.full-width {
  width: 100%;
}

.price-preview-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 14px 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.06), rgba(14, 165, 233, 0.08));
  border: 1px solid rgba(191, 208, 242, 0.9);
}

.price-preview-label {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: #2563eb;
}

.price-preview-card strong {
  margin-top: 6px;
  font-size: 24px;
  line-height: 1.2;
  color: #0f172a;
}

.price-preview-card p {
  margin: 8px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #64748b;
}

.upload-panel :deep(.el-upload--picture-card) {
  width: 148px;
  height: 148px;
  border-radius: 22px;
  border: 1px dashed rgba(59, 130, 246, 0.4);
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.8), rgba(248, 250, 252, 0.96));
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #2563eb;
}

.upload-icon {
  width: 40px;
  height: 40px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(37, 99, 235, 0.12);
  font-size: 26px;
}

.editor-shell {
  overflow: hidden;
  border-radius: 22px;
  border: 1px solid rgba(203, 213, 225, 0.85);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(248, 250, 252, 0.96));
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
}

.editor-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.9);
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.96), rgba(241, 245, 249, 0.96));
}

.editor-topbar-left,
.editor-topbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.editor-badge {
  display: inline-flex;
  align-items: center;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
}

.editor-helper,
.editor-topbar-right span {
  font-size: 12px;
  color: #64748b;
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 14px 16px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.88);
  background: rgba(255, 255, 255, 0.85);
}

.toolbar-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-right: 10px;
  margin-right: 2px;
  border-right: 1px solid rgba(226, 232, 240, 0.88);
}

.toolbar-group:last-child {
  border-right: none;
  padding-right: 0;
}

.toolbar-group :deep(.el-button) {
  border-radius: 12px;
}

.editor-canvas {
  padding: 18px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(248, 250, 252, 0.96));
}

.rich-editor {
  min-height: 260px;
  padding: 22px 24px;
  border-radius: 18px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(255, 255, 255, 0.94));
  color: #334155;
  line-height: 1.9;
  outline: none;
  box-shadow:
    inset 0 1px 2px rgba(15, 23, 42, 0.03),
    0 8px 22px rgba(15, 23, 42, 0.04);
}

.rich-editor:focus {
  border-color: rgba(37, 99, 235, 0.48);
  box-shadow:
    0 0 0 4px rgba(37, 99, 235, 0.08),
    0 14px 32px rgba(37, 99, 235, 0.08);
}

.rich-editor:empty::before {
  content: attr(data-placeholder);
  color: #94a3b8;
}

.editor-footer {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 16px 14px;
  border-top: 1px solid rgba(226, 232, 240, 0.82);
  background: rgba(248, 250, 252, 0.92);
  font-size: 12px;
  color: #64748b;
}

.rich-editor :deep(h3),
.rich-preview :deep(h3) {
  margin: 0 0 14px;
  font-size: 22px;
  color: #0f172a;
}

.rich-editor :deep(p),
.rich-preview :deep(p) {
  margin: 0 0 14px;
}

.rich-editor :deep(ul),
.rich-editor :deep(ol),
.rich-preview :deep(ul),
.rich-preview :deep(ol) {
  margin: 0 0 14px;
  padding-left: 22px;
}

.rich-editor :deep(li),
.rich-preview :deep(li) {
  margin-bottom: 8px;
}

.rich-editor :deep(blockquote),
.rich-preview :deep(blockquote) {
  margin: 0 0 14px;
  padding: 14px 18px;
  border-left: 4px solid #60a5fa;
  border-radius: 0 14px 14px 0;
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.9), rgba(248, 250, 252, 0.95));
  color: #1e3a8a;
}

.rich-editor :deep(pre),
.rich-preview :deep(pre) {
  margin: 0 0 14px;
  padding: 16px 18px;
  border-radius: 16px;
  background: #0f172a;
  color: #e2e8f0;
  overflow-x: auto;
  font-size: 13px;
  line-height: 1.7;
}

.rich-editor :deep(code),
.rich-preview :deep(code) {
  font-family: Consolas, Monaco, 'Courier New', monospace;
}

.rich-editor :deep(a),
.rich-preview :deep(a) {
  color: #2563eb;
  text-decoration: underline;
  word-break: break-all;
}

.rich-editor :deep(figure),
.rich-preview :deep(figure) {
  margin: 0 0 16px;
}

.rich-editor :deep(img),
.rich-preview :deep(img) {
  display: block;
  max-width: 100%;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.rich-editor :deep(figcaption),
.rich-preview :deep(figcaption) {
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.stack-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.stack-list.compact {
  gap: 12px;
}

.dynamic-card {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.95), rgba(255, 255, 255, 0.95));
  border: 1px solid rgba(226, 232, 240, 0.88);
}

.dynamic-card.soft {
  background: rgba(248, 250, 252, 0.82);
}

.dynamic-header {
  margin-bottom: 14px;
}

.dynamic-header span,
.subsection-header h4 {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
}

.subsection + .subsection {
  margin-top: 26px;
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
  padding: 14px;
  border-radius: 18px;
  background: rgba(248, 250, 252, 0.82);
  border: 1px solid rgba(226, 232, 240, 0.88);
}

.tag-chip {
  height: 32px;
  border-radius: 999px;
  padding: 0 12px;
}

.tag-input {
  width: 180px;
}

.action-row {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 6px;
}

.ghost-btn {
  border-radius: 14px;
  border: 1px solid rgba(148, 163, 184, 0.3);
  background: rgba(255, 255, 255, 0.8);
}

.primary-btn {
  border: none;
  border-radius: 14px;
  padding-inline: 24px;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  box-shadow: 0 14px 28px rgba(37, 99, 235, 0.22);
}

.preview-cover {
  position: relative;
  min-height: 220px;
  border-radius: 24px;
  background-size: cover;
  background-position: center;
  overflow: hidden;
}

.preview-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 22px;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.08), rgba(15, 23, 42, 0.74));
  color: #f8fafc;
}

.preview-method {
  align-self: flex-start;
  margin-bottom: 12px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(8px);
  font-size: 12px;
  font-weight: 700;
}

.preview-price {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  margin-bottom: 12px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.22);
  font-size: 12px;
  font-weight: 700;
  color: #f8fafc;
}

.preview-overlay h4 {
  margin: 0 0 8px;
  font-size: 24px;
  line-height: 1.2;
}

.preview-overlay p {
  margin: 0;
  color: rgba(241, 245, 249, 0.9);
  line-height: 1.6;
}

.preview-block + .preview-block {
  margin-top: 18px;
}

.preview-label {
  margin-bottom: 8px;
  font-size: 12px;
  font-weight: 700;
  color: #64748b;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.preview-value {
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(15, 23, 42, 0.05);
  color: #0f172a;
}

.mono {
  font-family: Consolas, Monaco, 'Courier New', monospace;
  word-break: break-all;
}

.mini-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.mini-list span,
.preview-tags span,
.forum-tag-list span {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.08);
  color: #1d4ed8;
  font-size: 13px;
}

.preview-tags,
.forum-tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.placeholder-tag {
  background: rgba(148, 163, 184, 0.12) !important;
  color: #64748b !important;
}

.preview-description {
  margin: 0;
  color: #475569;
  line-height: 1.8;
}

.rich-preview {
  white-space: normal;
}

.forum-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(300px, 0.85fr);
  gap: 22px;
}

.forum-post-card {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding: 18px;
  border-radius: 22px;
  background:
    radial-gradient(circle at top right, rgba(96, 165, 250, 0.18), transparent 34%),
    linear-gradient(180deg, rgba(248, 250, 252, 0.96), rgba(255, 255, 255, 0.98));
  border: 1px solid rgba(226, 232, 240, 0.88);
}

.forum-avatar {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  color: #fff;
  font-size: 20px;
  font-weight: 700;
}

.forum-post-main h4 {
  margin: 2px 0 10px;
  font-size: 20px;
  color: #0f172a;
}

.forum-cover {
  display: block;
  width: 100%;
  max-height: 220px;
  object-fit: cover;
  border-radius: 18px;
  margin-bottom: 14px;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.forum-intro {
  font-size: 14px;
  color: #2563eb;
}

.forum-post-main p {
  margin: 0 0 16px;
  color: #475569;
  line-height: 1.8;
  white-space: pre-wrap;
}

@media (max-width: 1180px) {
  .panel-grid,
  .forum-layout {
    grid-template-columns: 1fr;
  }

  .preview-column {
    order: -1;
  }
}

@media (max-width: 960px) {
  .hero-card {
    grid-template-columns: 1fr;
    padding: 26px 22px;
  }

  .two-col,
  .three-col,
  .parameter-grid {
    grid-template-columns: 1fr;
  }

  .toolbar-group {
    border-right: none;
    padding-right: 0;
  }

  .action-row {
    justify-content: stretch;
    flex-direction: column-reverse;
  }

  .action-row .el-button {
    width: 100%;
  }
}

@media (max-width: 640px) {
  .publish-page {
    margin-top: 78px;
    padding: 0 12px 24px;
  }

  .editor-card :deep(.el-card__header),
  .preview-card :deep(.el-card__header),
  .forum-preview :deep(.el-card__header) {
    padding: 18px 18px 0;
  }

  .editor-card :deep(.el-card__body),
  .preview-card :deep(.el-card__body),
  .forum-preview :deep(.el-card__body) {
    padding: 18px;
  }

  .section-heading,
  .preview-heading,
  .subsection-header,
  .dynamic-header,
  .editor-topbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .editor-canvas {
    padding: 12px;
  }

  .rich-editor {
    min-height: 220px;
    padding: 18px;
  }

  .preview-overlay h4 {
    font-size: 20px;
  }

  .forum-post-card {
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .publish-page {
    margin-top: 74px;
    padding: 0 8px 20px;
  }

  .hero-card {
    padding: 20px 16px;
    border-radius: 20px;
  }

  .hero-card h1 {
    font-size: 26px;
  }

  .toolbar-group,
  .tags-box,
  .mini-list,
  .preview-tags,
  .forum-tag-list {
    align-items: stretch;
    flex-direction: column;
  }

  .tag-input,
  .toolbar-group .el-button,
  .mini-list span,
  .preview-tags span,
  .forum-tag-list span {
    width: 100%;
  }

  .dynamic-header {
    align-items: flex-start;
    flex-direction: column;
    gap: 8px;
  }
}
</style>
