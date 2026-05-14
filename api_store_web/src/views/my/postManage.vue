<template>
  <div class="post-manage-page" v-loading="loading">
    <section class="hero-card">
      <div class="hero-copy">
        <button class="back-button" @click="goBack">返回个人中心</button>
        <span class="eyebrow">Community Studio</span>
        <h1>管理你的帖子</h1>
        <p>
          延续发布页和 API 管理页的编辑体验，把标题、简介、正文和封面整理清楚；保存后可根据状态继续上架、下架或重新提交审核。
        </p>
        <div class="hero-pills">
          <span>{{ publishStatusText }}</span>
          <span>{{ auditStatusText }}</span>
          <span>{{ currentCategoryName }}</span>
        </div>
      </div>
      <div class="hero-stats">
        <div class="stat-card">
          <strong>{{ form.viewCount || 0 }}</strong>
          <span>浏览量</span>
        </div>
        <div class="stat-card">
          <strong>{{ form.likeCount || 0 }}</strong>
          <span>点赞数</span>
        </div>
        <div class="stat-card">
          <strong>{{ form.commentCount || 0 }}</strong>
          <span>评论数</span>
        </div>
      </div>
    </section>

    <section class="workspace">
      <div class="panel-grid">
        <div class="editor-column">
          <el-alert
            v-if="currentAuditStatus === 2"
            type="warning"
            :closable="false"
            class="status-alert"
          >
            <template #title>
              当前帖子已被驳回。建议先根据审核意见调整内容，再点击“重新提交审核”。
            </template>
          </el-alert>

          <el-card shadow="never" class="editor-card">
            <template #header>
              <div class="section-heading">
                <div>
                  <h3>基础信息</h3>
                  <p>先把帖子归属、标题和简介整理清楚，方便读者快速理解主题。</p>
                </div>
                <span class="section-badge">Step 1</span>
              </div>
            </template>

            <el-form label-position="top" class="publish-form">
              <div class="form-grid two-col">
                <el-form-item label="帖子标题">
                  <el-input v-model="form.title" maxlength="80" show-word-limit placeholder="例如：接口鉴权怎么设计更合理？" />
                </el-form-item>
                <el-form-item label="论坛分类">
                  <el-select v-model="form.categoryId" placeholder="请选择分类" filterable>
                    <el-option
                      v-for="item in categories"
                      :key="item.categoryId"
                      :label="item.categoryName"
                      :value="item.categoryId"
                    />
                  </el-select>
                  <div class="field-tip">如果分类还没加载出来，可以稍后再试或先保持当前分类。</div>
                </el-form-item>
              </div>

              <el-form-item label="帖子简介">
                <el-input
                  v-model="form.postIntro"
                  type="textarea"
                  :rows="3"
                  maxlength="180"
                  show-word-limit
                  placeholder="用一两句话说明这篇帖子主要讨论什么，帮助列表页快速吸引读者。"
                />
              </el-form-item>

              <el-form-item label="封面图片">
                <el-input v-model="form.postImg" placeholder="请输入封面图片地址" />
                <div class="field-tip">建议使用横向封面，论坛列表卡片会更协调。</div>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card shadow="never" class="editor-card">
            <template #header>
              <div class="section-heading">
                <div>
                  <h3>正文内容</h3>
                  <p>支持标题、链接、图片和代码块，让技术讨论更清晰也更易读。</p>
                </div>
                <span class="section-badge">Step 2</span>
              </div>
            </template>

            <div class="editor-shell">
              <div class="editor-topbar">
                <div class="editor-topbar-left">
                  <span class="editor-badge">Rich Text</span>
                  <span class="editor-helper">适合整理经验总结、问题背景和解决过程</span>
                </div>
                <div class="editor-topbar-right">
                  <span>{{ plainContentLength }} 字</span>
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
                  ref="contentEditorRef"
                  class="rich-editor"
                  contenteditable="true"
                  data-placeholder="写下你的问题背景、思路、踩坑记录或经验总结"
                  @input="handleContentInput"
                  @blur="syncContentFromEditor"
                />
              </div>
              <div class="editor-footer">
                <span>提示：先选中文本再插入链接，正文会更清晰；技术帖也很适合穿插代码块和步骤列表。</span>
              </div>
            </div>
          </el-card>

          <el-card shadow="never" class="editor-card">
            <template #header>
              <div class="section-heading">
                <div>
                  <h3>保存与预览</h3>
                  <p>建议每次大幅修改后先保存，再决定是否执行上架或重新提交。</p>
                </div>
                <span class="section-badge">Final</span>
              </div>
            </template>

            <div class="action-row">
              <el-button size="large" class="ghost-btn" @click="goPreview">查看用户侧详情</el-button>
              <el-button size="large" type="primary" class="primary-btn" :loading="saving" @click="handleEditSubmit">
                保存修改
              </el-button>
            </div>
          </el-card>
        </div>

        <div class="preview-column">
          <el-card shadow="never" class="preview-card">
            <template #header>
              <div class="preview-heading">
                <div>
                  <h3>管理面板</h3>
                  <p>这里保留帖子审核与运营动作，减少误操作。</p>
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
                <button :disabled="operating" @click="goPreview">查看论坛详情</button>
                <button :disabled="operating || currentAuditStatus !== 2" @click="handleResubmit">
                  重新提交审核
                </button>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ApiForumCategoryList } from '@/http/data/forum'
import {
  getMyPostDetail,
  offlineMyPost,
  onlineMyPost,
  resubmitMyPost,
  updateMyPost
} from '@/http/data/usercenter'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const operating = ref(false)
const contentEditorRef = ref(null)
const currentStatus = ref(Number(route.query.status ?? 0))
const currentAuditStatus = ref(Number(route.query.auditStatus ?? 0))
const categories = ref([])

const form = reactive({
  postId: '',
  categoryId: '',
  title: '',
  content: '',
  postImg: '',
  postIntro: '',
  auditOpinion: '',
  viewCount: 0,
  likeCount: 0,
  commentCount: 0,
  createTime: ''
})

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

const currentCategoryName = computed(() => {
  return categories.value.find((item) => item.categoryId === form.categoryId)?.categoryName || '未选择分类'
})

const auditOpinionText = computed(() => {
  if (currentAuditStatus.value === 0) return '你的帖子正在等待审核，请留意后续审核状态变化。'
  if (currentAuditStatus.value === 1) return '该帖子已通过审核，可以继续维护内容并观察讨论热度。'
  if (currentAuditStatus.value === 2) return '该帖子未通过审核，请根据审核意见修改后重新提交。'
  return '暂无审核意见。'
})

const shelfActionText = computed(() => {
  return currentStatus.value === 1 ? '下架帖子' : '上架帖子'
})

const actionTip = computed(() => {
  if (currentAuditStatus.value === 2) {
    return '建议先保存这次修改，再点击“重新提交审核”，这样新内容会和驳回记录一起进入下一轮审核。'
  }
  if (currentStatus.value === 1) {
    return '当前帖子正在对外展示，修改后建议先保存，再确认是否继续保持上架状态。'
  }
  return '如果内容已经完善，可以先保存修改，再根据需要选择上架或等待审核。'
})

const stats = computed(() => [
  { label: '浏览量', value: form.viewCount || 0 },
  { label: '点赞数', value: form.likeCount || 0 },
  { label: '评论数', value: form.commentCount || 0 },
  { label: '创建时间', value: form.createTime ? form.createTime.slice(0, 10) : '未知' }
])

const plainContentLength = computed(() => {
  return String(form.content || '').replace(/<[^>]+>/g, '').trim().length
})

const focusContentEditor = () => {
  contentEditorRef.value?.focus()
}

const syncContentFromEditor = () => {
  form.content = contentEditorRef.value?.innerHTML || ''
}

const handleContentInput = () => {
  syncContentFromEditor()
}

const formatRichText = (command, value = null) => {
  focusContentEditor()
  document.execCommand(command, false, value)
  syncContentFromEditor()
}

const applyBlock = (tag) => {
  focusContentEditor()
  document.execCommand('formatBlock', false, tag)
  syncContentFromEditor()
}

const insertHtmlAtCursor = (html) => {
  focusContentEditor()
  document.execCommand('insertHTML', false, html)
  syncContentFromEditor()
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

  focusContentEditor()
  const selectedText = window.getSelection?.()?.toString()?.trim()
  const linkText = selectedText || url
  document.execCommand(
    'insertHTML',
    false,
    `<a href="${url}" target="_blank" rel="noopener noreferrer">${linkText}</a>`
  )
  syncContentFromEditor()
}

const insertImage = () => {
  const url = window.prompt('请输入图片地址，例如 https://example.com/demo.png')
  if (!url) return

  const altText = window.prompt('请输入图片说明（可选）', '帖子配图') || ''
  const safeUrl = url.replace(/"/g, '&quot;')
  const safeAlt = altText.replace(/"/g, '&quot;')
  insertHtmlAtCursor(`<figure><img src="${safeUrl}" alt="${safeAlt}" /><figcaption>${safeAlt}</figcaption></figure><p><br></p>`)
}

const insertCodeBlock = () => {
  focusContentEditor()
  const selectedText = window.getSelection?.()?.toString() || ''
  const codeText = selectedText ? escapeHtml(selectedText) : '// 在这里输入示例代码'
  insertHtmlAtCursor(`<pre><code>${codeText}</code></pre><p><br></p>`)
}

const clearFormatting = () => {
  focusContentEditor()
  document.execCommand('removeFormat')
  syncContentFromEditor()
}

const loadCategories = async () => {
  try {
    const res = await ApiForumCategoryList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      categories.value = [...res.data].sort((a, b) => (a.sort || 0) - (b.sort || 0))
    }
  } catch (error) {
    console.error('获取论坛分类失败:', error)
  }
}

const loadDetail = async () => {
  const postId = route.params.id
  if (!postId) return

  loading.value = true
  try {
    const res = await getMyPostDetail({ postId })
    if (res && res.code === 200 && res.data) {
      const data = res.data
      form.postId = postId
      form.categoryId = data.categoryId || ''
      form.title = data.title || ''
      form.content = data.content || ''
      form.postImg = data.postImg || ''
      form.postIntro = data.postIntro || ''
      form.auditOpinion = data.auditOpinion || ''
      form.viewCount = Number(data.viewCount) || 0
      form.likeCount = Number(data.likeCount) || 0
      form.commentCount = Number(data.commentCount) || 0
      form.createTime = data.createTime || ''

      if (typeof data.status !== 'undefined' && data.status !== null) {
        currentStatus.value = Number(data.status)
      }
      if (typeof data.auditStatus !== 'undefined' && data.auditStatus !== null) {
        currentAuditStatus.value = Number(data.auditStatus)
      }
    } else {
      ElMessage.warning(res?.msg || '获取帖子详情失败')
    }
  } catch (error) {
    console.error('获取帖子管理详情失败:', error)
    ElMessage.error('获取帖子详情失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

const buildPayload = () => ({
  postId: form.postId,
  categoryId: form.categoryId,
  title: form.title,
  content: form.content,
  postImg: form.postImg,
  postIntro: form.postIntro
})

const validateForm = () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入帖子标题')
    return false
  }
  if (!form.categoryId) {
    ElMessage.warning('请选择论坛分类')
    return false
  }
  if (!form.postIntro.trim()) {
    ElMessage.warning('请输入帖子简介')
    return false
  }
  if (!String(form.content || '').replace(/<[^>]+>/g, '').trim()) {
    ElMessage.warning('请输入帖子正文')
    return false
  }
  return true
}

const goBack = () => {
  router.push('/My')
}

const goPreview = () => {
  router.push(`/Forum/${route.params.id}`)
}

const handleEditSubmit = async () => {
  if (!form.postId || !validateForm()) return
  saving.value = true
  try {
    const res = await updateMyPost(buildPayload())
    if (res && res.code === 200) {
      ElMessage.success('帖子信息已更新，当前不会自动重新提交审核')
      await loadDetail()
    } else {
      ElMessage.error(res?.msg || '保存失败')
    }
  } catch (error) {
    console.error('更新帖子失败:', error)
    ElMessage.error('保存失败，请稍后再试')
  } finally {
    saving.value = false
  }
}

const handleShelfAction = async () => {
  if (!form.postId) return
  operating.value = true
  try {
    const action = currentStatus.value === 1 ? offlineMyPost : onlineMyPost
    const res = await action({ postId: form.postId })
    if (res && res.code === 200) {
      currentStatus.value = currentStatus.value === 1 ? 2 : 1
      ElMessage.success(currentStatus.value === 1 ? '帖子已上架' : '帖子已下架')
    } else {
      ElMessage.error(res?.msg || '操作失败')
    }
  } catch (error) {
    console.error('更新帖子上下架状态失败:', error)
    ElMessage.error('操作失败，请稍后再试')
  } finally {
    operating.value = false
  }
}

const handleResubmit = async () => {
  if (!form.postId || !validateForm()) return
  operating.value = true
  try {
    const updateRes = await updateMyPost(buildPayload())
    if (!(updateRes && updateRes.code === 200)) {
      ElMessage.error(updateRes?.msg || '保存修改失败，无法重新提交')
      return
    }

    const res = await resubmitMyPost({ postId: form.postId })
    if (res && res.code === 200) {
      currentStatus.value = 0
      currentAuditStatus.value = 0
      form.auditOpinion = ''
      ElMessage.success('已重新提交审核，当前状态已重置为待审核')
    } else {
      ElMessage.error(res?.msg || '重新提交失败')
    }
  } catch (error) {
    console.error('重新提交帖子审核失败:', error)
    ElMessage.error('重新提交失败，请稍后再试')
  } finally {
    operating.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadDetail()
})

watch(
  () => form.content,
  async (value) => {
    await nextTick()
    if (!contentEditorRef.value) return
    if (contentEditorRef.value.innerHTML !== value) {
      contentEditorRef.value.innerHTML = value || ''
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.post-manage-page {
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
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  padding: 24px;
  margin-bottom: 20px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.12), transparent 38%),
    rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.hero-copy {
  max-width: 700px;
}

.back-button {
  appearance: none;
  border: 1px solid #d8e1ef;
  background: #ffffff;
  color: #334155;
  border-radius: 999px;
  padding: 8px 14px;
  cursor: pointer;
  transition: all 0.25s ease;
}

.back-button:hover {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
}

.eyebrow {
  display: inline-block;
  margin-top: 16px;
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--brand);
  font-weight: 700;
}

.hero-card h1 {
  margin: 10px 0 12px;
  font-size: 34px;
  line-height: 1.2;
  color: var(--text-main);
}

.hero-card p {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-sub);
}

.hero-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.hero-pills span {
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 13px;
  color: #475569;
  background: #eef4ff;
  border: 1px solid #d8e6ff;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  width: min(360px, 100%);
}

.stat-card {
  min-height: 96px;
  padding: 16px;
  border-radius: 18px;
  background: #ffffff;
  border: 1px solid #e5ebf4;
}

.stat-card strong {
  display: block;
  font-size: 28px;
  line-height: 1.1;
  color: var(--text-main);
}

.stat-card span {
  display: block;
  margin-top: 8px;
  font-size: 13px;
  color: var(--text-sub);
}

.workspace {
  margin-top: 4px;
}

.panel-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 20px;
}

.editor-column {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.preview-column {
  position: sticky;
  top: 96px;
  height: fit-content;
}

.status-alert {
  border-radius: 18px;
}

.editor-card,
.preview-card {
  border-radius: 20px;
  border: 1px solid #e5ebf4;
  background: rgba(255, 255, 255, 0.92);
}

.section-heading,
.preview-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.section-heading h3,
.preview-heading h3 {
  margin: 0;
  font-size: 20px;
  line-height: 1.3;
  color: var(--text-main);
}

.section-heading p,
.preview-heading p {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
}

.section-badge {
  padding: 6px 12px;
  border-radius: 999px;
  background: #eff6ff;
  border: 1px solid #dbeafe;
  color: var(--brand);
  font-size: 12px;
  font-weight: 700;
}

.publish-form :deep(.el-form-item__label) {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.form-grid {
  display: grid;
  gap: 16px;
}

.two-col {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.field-tip {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}

.editor-shell {
  overflow: hidden;
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  background: #f8fbff;
}

.editor-topbar,
.editor-toolbar,
.editor-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
}

.editor-topbar {
  border-bottom: 1px solid #e5ebf4;
  background: rgba(255, 255, 255, 0.85);
}

.editor-topbar-left,
.toolbar-group {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.editor-topbar-right,
.editor-helper,
.editor-footer {
  font-size: 12px;
  color: #94a3b8;
}

.editor-badge {
  padding: 5px 10px;
  border-radius: 999px;
  background: #2563eb;
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
}

.editor-toolbar {
  flex-wrap: wrap;
  justify-content: flex-start;
  border-bottom: 1px solid #e5ebf4;
  background: rgba(255, 255, 255, 0.78);
}

.editor-canvas {
  padding: 16px;
}

.rich-editor {
  min-height: 360px;
  padding: 18px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid #e5ebf4;
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-main);
  outline: none;
}

.rich-editor:empty::before {
  content: attr(data-placeholder);
  color: #9aa6b2;
}

.rich-editor :deep(img) {
  max-width: 100%;
  border-radius: 12px;
}

.rich-editor :deep(pre) {
  overflow-x: auto;
  padding: 14px;
  border-radius: 12px;
  background: #0f172a;
  color: #e2e8f0;
}

.editor-footer {
  justify-content: flex-start;
  border-top: 1px solid #e5ebf4;
  background: rgba(255, 255, 255, 0.78);
}

.action-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.ghost-btn,
.primary-btn {
  min-width: 140px;
  height: 44px;
  border-radius: 14px;
}

.preview-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.mini-stat-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.mini-stat {
  padding: 14px;
  border-radius: 16px;
  background: #f8fbff;
  border: 1px solid #e7eef9;
}

.mini-stat strong {
  display: block;
  font-size: 18px;
  color: var(--text-main);
}

.mini-stat span {
  display: block;
  margin-top: 6px;
  font-size: 12px;
  color: var(--text-sub);
}

.audit-box,
.action-tip {
  padding: 16px;
  border-radius: 18px;
  background: #ffffff;
  border: 1px solid #e5ebf4;
}

.audit-box.rejected {
  background: #fff7ed;
  border-color: #fdba74;
}

.audit-box strong,
.action-tip span {
  display: block;
  font-size: 15px;
  font-weight: 700;
  color: var(--text-main);
}

.audit-box p,
.action-tip p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
}

.operation-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.operation-list button {
  appearance: none;
  width: 100%;
  height: 42px;
  border: 1px solid #dbe5f3;
  border-radius: 14px;
  background: #ffffff;
  color: #334155;
  cursor: pointer;
  transition: all 0.25s ease;
}

.operation-list button:hover:not(:disabled) {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
}

.operation-list button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

@media (max-width: 1080px) {
  .hero-card,
  .panel-grid {
    grid-template-columns: 1fr;
    display: grid;
  }

  .preview-column {
    position: static;
  }
}

@media (max-width: 768px) {
  .post-manage-page {
    padding: 16px;
    border-radius: 18px;
  }

  .hero-card {
    padding: 18px;
  }

  .hero-card h1 {
    font-size: 28px;
  }

  .hero-stats,
  .two-col,
  .mini-stat-list {
    grid-template-columns: 1fr;
  }

  .editor-topbar,
  .editor-toolbar,
  .action-row {
    flex-direction: column;
    align-items: stretch;
  }

  .rich-editor {
    min-height: 280px;
  }
}

@media (max-width: 480px) {
  .post-manage-page {
    margin-top: 74px;
    padding: 12px 8px 20px;
  }

  .hero-card,
  .editor-card,
  .preview-card,
  .side-card {
    border-radius: 18px;
  }

  .hero-card h1 {
    font-size: 24px;
  }

  .hero-pills,
  .toolbar-group {
    align-items: stretch;
    flex-direction: column;
  }

  .hero-pills span,
  .toolbar-group .el-button,
  .ghost-btn,
  .primary-btn {
    width: 100%;
  }

  .action-row {
    flex-direction: column;
  }

  .rich-editor {
    min-height: 240px;
    padding: 14px;
  }
}
</style>
