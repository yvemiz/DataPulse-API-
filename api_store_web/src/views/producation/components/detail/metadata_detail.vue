<template>
  <div class="metadata-detail">
    <div class="metadata-main">
      <div class="metadata-header">
        <div class="tab-group">
          <div class="tab-item" :class="{ active: activeTab === 'intro' }" @click="activeTab = 'intro'">接口介绍</div>
          <div class="tab-item" :class="{ active: activeTab === 'doc' }" @click="activeTab = 'doc'">接口文档</div>
        </div>
        <el-button
          :type="subscribed ? 'success' : 'primary'"
          class="apply-btn"
          :loading="subscribeLoading"
          @click="toggleSubscribe"
        >
          {{ subscribed ? '已订阅，点击取消' : '立即订阅' }}
        </el-button>
      </div>

      <template v-if="activeTab === 'intro'">
        <div class="feature-wrapper">
          <div class="feature-left">
            <div class="feature-grid">
              <div class="feature-item">
                <div class="feature-title">接口名称</div>
                <div class="feature-desc">{{ detailData.apiName || '加载中...' }}</div>
              </div>
              <div class="feature-item">
                <div class="feature-title">协议类型</div>
                <div class="feature-desc">
                  <el-tag v-if="detailData.protocolType === 1" type="success" size="small">MCP 服务</el-tag>
                  <span v-else>REST API</span>
                </div>
              </div>
              <div v-if="detailData.protocolType === 1" class="feature-item">
                <div class="feature-title">Server URL</div>
                <div class="feature-desc mono" style="word-break: break-all;">{{ detailData.mcpServerUrl || '暂无数据' }}</div>
              </div>
              <div v-else class="feature-item">
                <div class="feature-title">请求方式</div>
                <div class="feature-desc">{{ detailData.requestMethod || '暂无数据' }}</div>
              </div>
              <div class="feature-item">
                <div class="feature-title">API 描述</div>
                <div class="feature-desc">{{ detailData.shortDesc || '暂无描述' }}</div>
              </div>
              <div v-if="detailData.protocolType !== 1" class="feature-item">
                <div class="feature-title">返回格式</div>
                <div class="feature-desc">{{ detailData.responseType || '暂无数据' }}</div>
              </div>
              <div class="feature-item">
                <div class="feature-title">价格</div>
                <div class="feature-desc">{{ priceDisplayText }}</div>
              </div>
              <div class="feature-item">
                <div class="feature-title">标签</div>
                <div class="feature-desc">
                  <el-tag
                    v-for="(tag, index) in detailData.parsedTags"
                    :key="index"
                    size="small"
                    style="margin-right: 4px; margin-bottom: 4px">
                    {{ tag }}
                  </el-tag>
                  <span v-if="!detailData.parsedTags?.length">暂无标签</span>
                </div>
              </div>
            </div>
          </div>

          <div class="feature-right">
            <div class="illustration-wrapper">
              <div class="illustration-base">
                <div class="illustration-circle"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="scene-section" v-if="detailData.parsedScenarios && detailData.parsedScenarios.length">
          <div class="scene-title">应用场景</div>
          <div class="scene-cards">
            <div class="scene-card" v-for="(item, index) in detailData.parsedScenarios" :key="index">
              <div class="scene-card-title">{{ item.title }}</div>
              <div class="scene-card-desc">{{ item.desc }}</div>
            </div>
          </div>
        </div>

        <div class="scene-section" v-if="detailData.protocolType === 1 && detailData.mcpTools?.length">
          <div class="scene-title">MCP Tools ({{ detailData.mcpTools.length }})</div>
          <div class="scene-cards">
            <div class="scene-card" v-for="(tool, index) in detailData.mcpTools" :key="index">
              <div class="scene-card-title">{{ tool.name || '未命名 Tool' }}</div>
              <div class="scene-card-desc">{{ tool.description || '暂无描述' }}</div>
              <pre v-if="tool.input_schema" class="mcp-schema">{{ JSON.stringify(tool.input_schema, null, 2) }}</pre>
            </div>
          </div>
        </div>

        <el-card class="comment-section" shadow="never">
          <div class="comment-header">
            <div class="comment-title">评论列表</div>
            <div class="comment-actions">
              <el-button size="small" type="success" @click="openCommentDialog">撰写评论</el-button>
            </div>
          </div>
          <div class="comment-list">
            <div class="comment-item" v-for="c in comments" :key="c.id" :data-comment-id="c.id">
              <div class="comment-left">
                <el-avatar :size="24" v-if="c.avatarUrl" :src="c.avatarUrl" class="clickable-avatar" @click="openUserProfile(c)" />
                <div v-else class="avatar-fallback">{{ c.initial }}</div>
              </div>
              <div class="comment-right">
                <div class="comment-meta">
                  <span class="comment-author">{{ c.author }}</span>
                  <span class="comment-date">{{ c.date }}</span>
                  <div class="comment-actions-inline">
                    <span class="action-btn" @click="onReply(c)">回复</span>
                    <div class="like-action" :class="{ active: c.liked }" @click="toggleLike(c)">
                      <template v-if="c.likes > 0">
                        <el-icon><Pointer /></el-icon>
                        <span>{{ c.likes }}</span>
                      </template>
                      <span v-else>点赞</span>
                    </div>
                  </div>
                </div>
                <div class="comment-content">{{ c.content }}</div>

                <div v-if="c.replies && c.replies.length" class="comment-replies">
                  <div class="comment-reply" v-for="(reply, rIndex) in (c.showAllReplies ? c.replies : c.replies.slice(0, 2))" :key="rIndex" :data-comment-id="reply.id">
                    <div class="reply-meta">
                      <el-avatar :size="20" v-if="reply.avatarUrl" :src="reply.avatarUrl" class="clickable-avatar" @click="openUserProfile(reply)" />
                      <span class="reply-author">
                        {{ reply.author }}
                        <span v-if="reply.replyTo" class="reply-target">回复 @{{ reply.replyTo }}</span>
                      </span>
                      <span class="reply-date">{{ reply.date }}</span>
                      <div class="comment-actions-inline">
                        <span class="action-btn" @click="onReply(reply)">回复</span>
                        <div class="like-action" :class="{ active: reply.liked }" @click="toggleLike(reply)">
                          <template v-if="reply.likes > 0">
                            <el-icon><Pointer /></el-icon>
                            <span>{{ reply.likes }}</span>
                          </template>
                          <span v-else>点赞</span>
                        </div>
                      </div>
                    </div>
                    <div class="reply-content">{{ reply.content }}</div>
                  </div>
                  <div v-if="c.replies.length > 2" class="reply-toggle" @click="c.showAllReplies = !c.showAllReplies">
                    {{ c.showAllReplies ? '收起' : '查看更多回复 (' + (c.replies.length - 2) + ')' }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <el-dialog v-model="commentDialogVisible" :title="replyingComment ? '回复评论' : '撰写评论'" width="35%" @close="cancelComment">
          <div v-if="replyingComment" class="reply-target-info">
            正在回复：<span class="target-author">@{{ replyingComment.author }}</span>
          </div>
          <el-input
            v-model="commentContent"
            :rows="4"
            type="textarea"
            :placeholder="replyingComment ? `回复 @${replyingComment.author}...` : '请输入您的评论...'" />
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="cancelComment">取消</el-button>
              <el-button type="primary" @click="submitComment">提交</el-button>
            </span>
          </template>
        </el-dialog>

        <UserProfileDrawer
          v-model="profileVisible"
          :user="selectedUser"
          @chat="startChat"
        />
      </template>

      <template v-else>
        <MetadataApi :data="detailData" />
      </template>
    </div>

    <div class="metadata-sidebar">
      <el-card class="sidebar-card" shadow="hover">
        <div class="sidebar-section-title">API 资讯</div>
        <ul class="sidebar-list">
          <li class="sidebar-item">
            <span class="sidebar-index">1.</span>
            <span class="sidebar-text">聚合数据带你了解人脸识别相关接口。</span>
          </li>
          <li class="sidebar-item">
            <span class="sidebar-index">2.</span>
            <span class="sidebar-text">什么是人脸对比接口及常见应用场景。</span>
          </li>
          <li class="sidebar-item">
            <span class="sidebar-index">3.</span>
            <span class="sidebar-text">接入人脸识别 API 时需要注意的安全要点。</span>
          </li>
          <li class="sidebar-item">
            <span class="sidebar-index">4.</span>
            <span class="sidebar-text">如何选择合适的人脸核验方案。</span>
          </li>
        </ul>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Pointer } from '@element-plus/icons-vue'
import { ApiDetail, ApiComment, ApiCommentAdd, ApiCommentLike } from '@/http/data/producation.js'
import { cancelSubscribeApi, getSubscribeStatus, subscribeApi } from '@/http/data/subscribe'
import { useUserStore } from '@/store/user'
import MetadataApi from './metadata_api.vue'
import UserProfileDrawer from '@/components/UserProfileDrawer.vue'
import { ensureCurrentUserId } from '@/utils/currentUser'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('intro')
const detailData = ref({})
const subscribed = ref(false)
const subscribeLoading = ref(false)
const profileVisible = ref(false)
const selectedUser = ref({})
const currentUserId = ref(userStore.userId || '')

const priceDisplayText = computed(() => {
  if (Number(detailData.value?.freeFlag) === 1) return '免费'
  return `¥${Number(detailData.value?.price || 0).toFixed(2)}`
})

const syncCurrentUserId = async () => {
  currentUserId.value = await ensureCurrentUserId(userStore)
}

const scrollToTargetComment = async () => {
  const targetCommentId = route.query.commentId
  if (!targetCommentId) return

  const targetInReply = comments.value.find((comment) =>
    comment.replies?.some((reply) => String(reply.id) === String(targetCommentId))
  )
  if (targetInReply) {
    targetInReply.showAllReplies = true
  }

  await nextTick()
  const target = document.querySelector(`[data-comment-id="${targetCommentId}"]`)
  if (!target) return

  target.scrollIntoView({
    behavior: 'smooth',
    block: 'center'
  })
  target.classList.add('is-target-comment')
  window.setTimeout(() => {
    target.classList.remove('is-target-comment')
  }, 2200)
}

const getDetail = async () => {
  const id = route.params.id
  if (id) {
    try {
      const res = await ApiDetail({ apiId: id })
      if (res && res.code === 200) {
        const data = res.data

        if (data.tags) {
          if (typeof data.tags === 'string') {
            try {
              const parsed = JSON.parse(data.tags)
              if (Array.isArray(parsed)) {
                data.parsedTags = parsed.map((t) => typeof t === 'object' ? (t.name || t.label || t.tagName || JSON.stringify(t)) : t)
              } else {
                data.parsedTags = []
              }
            } catch (e) {
              try {
                const cleanTags = data.tags.replace(/^\[|\]$/g, '')
                data.parsedTags = cleanTags ? cleanTags.split(',').map((t) => t.replace(/["']/g, '').trim()) : []
              } catch (e2) {
                data.parsedTags = []
              }
            }
          } else if (Array.isArray(data.tags)) {
            data.parsedTags = data.tags.map((t) => typeof t === 'object' ? (t.name || t.label || t.tagName || JSON.stringify(t)) : t)
          } else {
            data.parsedTags = []
          }
        } else {
          data.parsedTags = []
        }

        if (data.requestHeaders) {
          let headersList = []
          if (typeof data.requestHeaders === 'string') {
            try {
              const parsed = JSON.parse(data.requestHeaders)
              if (Array.isArray(parsed)) {
                headersList = parsed
              } else {
                headersList = Object.keys(parsed).map((k) => ({ name: k, value: parsed[k] }))
              }
            } catch (e) {
              console.warn('Headers parse error:', e)
            }
          } else if (Array.isArray(data.requestHeaders)) {
            headersList = data.requestHeaders
          } else if (typeof data.requestHeaders === 'object') {
            headersList = Object.keys(data.requestHeaders).map((k) => ({ name: k, value: data.requestHeaders[k] }))
          }

          data.parsedHeaders = headersList.map((h) => ({
            name: h.name || h.key || h.headerName || '',
            value: h.value || h.headerValue || ''
          }))
        } else {
          data.parsedHeaders = []
        }

        if (data.requestParams) {
          let paramsArr = []
          if (typeof data.requestParams === 'string') {
            try {
              paramsArr = JSON.parse(data.requestParams)
            } catch (e) {
              console.warn('Params parse error:', e)
            }
          } else if (Array.isArray(data.requestParams)) {
            paramsArr = data.requestParams
          }

          data.parsedParams = paramsArr.map((p) => ({
            ...p,
            name: p.name || p.fieldName || p.paramName || p.key || '',
            type: p.type || p.dataType || p.paramType || '',
            desc: p.desc || p.description || p.info || p.remark || '',
            required: (p.required === true || p.required === 'true' || p.required === '1' || p.required === '是' ||
              p.isMust === true || p.isMust === 'true' || p.isMust === '1' || p.isMust === '是') ? '是' : '否'
          }))
        } else {
          data.parsedParams = []
        }

        if (data.scenarios) {
          let scenariosArr = []
          if (typeof data.scenarios === 'string') {
            try {
              scenariosArr = JSON.parse(data.scenarios)
            } catch (e) {
              console.warn('Scenarios parse error:', e)
            }
          } else if (Array.isArray(data.scenarios)) {
            scenariosArr = data.scenarios
          }

          data.parsedScenarios = scenariosArr.map((s) => ({
            title: s.title || s.name || '',
            desc: s.desc || s.description || ''
          }))
        } else {
          data.parsedScenarios = []
        }

        if (data.protocolType === 1 && data.extInfo) {
          try {
            const ext = typeof data.extInfo === 'string' ? JSON.parse(data.extInfo) : data.extInfo
            data.mcpServerUrl = ext.mcpServerUrl || ''
            data.mcpTools = Array.isArray(ext.mcpTools) ? ext.mcpTools : []
          } catch (e) {
            data.mcpServerUrl = ''
            data.mcpTools = []
          }
        } else {
          data.mcpServerUrl = ''
          data.mcpTools = []
        }

        detailData.value = data
      }
    } catch (error) {
      console.error('获取详情失败:', error)
    }
  }
}

const commentDialogVisible = ref(false)
const commentContent = ref('')
const replyingComment = ref(null)

const getCommentSubmitErrorMessage = (message, target = 'api') => {
  const rawMessage = String(message || '').trim()
  if (!rawMessage) {
    return target === 'post' ? '评论发布失败，请稍后再试' : '评论发布失败，请稍后再试'
  }

  if (rawMessage.includes('未上线')) {
    return '该 API 还未上线，暂时不能评论'
  }

  if (rawMessage.includes('未发布')) {
    return target === 'post' ? '该帖子尚未发布，暂时不能评论' : '当前内容未发布，暂时不能评论'
  }

  return rawMessage
}

const openCommentDialog = () => {
  if (!ensureLogin('请先登录后再发表评论')) return
  commentDialogVisible.value = true
}

const onReply = (comment) => {
  if (!ensureLogin('请先登录后再回复评论')) return
  replyingComment.value = comment
  commentDialogVisible.value = true
}

const submitComment = async () => {
  if (!ensureLogin('请先登录后再发表评论')) return
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  const id = route.params.id
  if (!id) return

  try {
    const res = await ApiCommentAdd({
      apiId: id,
      content: commentContent.value.trim(),
      parentId: replyingComment.value ? replyingComment.value.id : ''
    })

    if (res && res.code === 200) {
      ElMessage.success('提交成功')
      commentDialogVisible.value = false
      commentContent.value = ''
      replyingComment.value = null
      getComments()
    } else {
      ElMessage.error(getCommentSubmitErrorMessage(res?.msg, 'api'))
    }
  } catch (error) {
    console.error('提交评论失败:', error)
    ElMessage.error(getCommentSubmitErrorMessage(error?.response?.data?.msg || error?.message, 'api'))
  }
}

const openUserProfile = (user) => {
  if (!ensureLogin('请先登录后再查看用户主页')) return

  selectedUser.value = {
    userId: user.userId || '',
    nickname: user.author || '社区开发者',
    avatar: user.avatarUrl || '',
    signature: user.content || '这位开发者留下了一条 API 体验评论。',
    source: 'API 评论用户',
    tags: [detailData.value?.apiName || 'API 交流', user.replyTo ? `回复 @${user.replyTo}` : '可发起私聊'].filter(Boolean)
  }
  profileVisible.value = true
}

const startChat = (user) => {
  syncCurrentUserId().then(() => {
    if (!user?.chatUserId || String(user.chatUserId) === String(currentUserId.value)) {
      ElMessage.warning('不能给自己发消息')
      return
    }

    profileVisible.value = false
    router.push({
      path: '/Message',
      query: {
        chatId: user.chatUserId,
        chatName: user.nickname,
        chatAvatar: user.avatar
      }
    })
  })
}

const cancelComment = () => {
  commentDialogVisible.value = false
  commentContent.value = ''
  replyingComment.value = null
}

const toggleLike = async (item) => {
  if (!ensureLogin('请先登录后再点赞')) return
  const originalLiked = item.liked
  const originalLikes = item.likes

  if (item.liked) {
    item.likes--
    item.liked = false
  } else {
    item.likes++
    item.liked = true
  }

  try {
    const res = await ApiCommentLike({ commentId: item.id })
    if (!(res && res.code === 200)) {
      item.liked = originalLiked
      item.likes = originalLikes
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    item.liked = originalLiked
    item.likes = originalLikes
    console.error('点赞请求失败:', error)
    ElMessage.error('点赞失败，请稍后再试')
  }
}

const getComments = async () => {
  const id = route.params.id
  if (!id) return
  try {
    const res = await ApiComment({ apiId: id })
    if (res && res.code === 200) {
      const rawList = res.data || []
      const map = {}
      const allComments = rawList.map((item) => {
        const comment = {
          id: item.commentId,
          userId: item.userId || '',
          author: item.nickname || item.userId || '匿名用户',
          initial: (item.nickname || item.userId || 'A')[0],
          avatarUrl: item.avatar || '',
          date: item.createTime || '刚刚',
          content: item.content,
          likes: item.likeCount || 0,
          liked: item.isLiked || false,
          replies: [],
          showAllReplies: false,
          parentId: item.parentId,
          replyTo: ''
        }
        map[comment.id] = comment
        return comment
      })

      const roots = []

      const findRootParent = (comment) => {
        if (!comment.parentId || !map[comment.parentId]) {
          return comment
        }
        return findRootParent(map[comment.parentId])
      }

      allComments.forEach((comment) => {
        if (comment.parentId && map[comment.parentId]) {
          const directParent = map[comment.parentId]
          comment.replyTo = directParent.author
          const rootParent = findRootParent(comment)
          rootParent.replies.push(comment)
        } else {
          roots.push(comment)
        }
      })

      roots.sort((a, b) => new Date(b.date) - new Date(a.date))
      roots.forEach((root) => {
        if (root.replies.length > 0) {
          root.replies.sort((a, b) => new Date(a.date) - new Date(b.date))
        }
      })

      comments.value = roots
      await scrollToTargetComment()
    }
  } catch (e) {
    console.error('获取评论失败:', e)
  }
}

const comments = ref([])

const ensureLogin = (message) => {
  if (userStore.token) return true
  ElMessage.warning(message)
  router.push({
    path: '/Login',
    query: { redirect: route.fullPath }
  })
  return false
}

const loadSubscribeStatus = async () => {
  const apiId = route.params.id
  if (!apiId || !userStore.token) {
    subscribed.value = false
    return
  }

  try {
    const res = await getSubscribeStatus({ apiId })
    if (res && res.code === 200 && res.data) {
      subscribed.value = !!res.data.subscribed
    }
  } catch (error) {
    console.error('获取订阅状态失败:', error)
  }
}

const toggleSubscribe = async () => {
  const apiId = route.params.id
  if (!apiId) return

  if (!userStore.token) {
    ElMessage.warning('请先登录后再订阅 API')
    router.push({
      path: '/Login',
      query: { redirect: route.fullPath }
    })
    return
  }

  subscribeLoading.value = true
  try {
    const action = subscribed.value ? cancelSubscribeApi : subscribeApi
    const res = await action({ apiId })
    if (res && res.code === 200) {
      subscribed.value = !subscribed.value
      ElMessage.success(subscribed.value ? '订阅成功' : '已取消订阅')
    } else {
      ElMessage.error(res?.msg || '操作失败')
    }
  } catch (error) {
    console.error('订阅操作失败:', error)
    ElMessage.error('订阅操作失败，请稍后再试')
  } finally {
    subscribeLoading.value = false
  }
}

watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      syncCurrentUserId()
      getDetail()
      getComments()
      loadSubscribeStatus()
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.metadata-detail {
  min-height: calc(100vh - 140px);
  display: flex;
  align-items: flex-start;
  gap: 24px;
  padding: 24px 32px;
  background-color: #ffffff;
  border-radius: 8px;
  max-width: 1150px;
  width: 100%;
  margin: 0 auto;
  margin-top: 90px;
}

.metadata-main {
  flex: 1;
}

.metadata-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;
}

.tab-group {
  display: flex;
  align-items: center;
  gap: 32px;
}

.tab-item {
  font-size: 16px;
  color: #606266;
  padding-bottom: 6px;
  cursor: pointer;
}

.tab-item.active {
  color: #409eff;
  border-bottom: 2px solid #409eff;
}

.apply-btn {
  padding: 0 24px;
}

.feature-wrapper {
  display: flex;
  align-items: stretch;
  margin-top: 24px;
}

.feature-left {
  flex: 1;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 40px;
  row-gap: 16px;
}

.feature-item {
  font-size: 14px;
  color: #303133;
}

.feature-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.feature-right {
  width: 320px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.illustration-wrapper {
  width: 260px;
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(180deg, #f3f7ff, #ffffff);
  border-radius: 24px;
  box-shadow: 0 8px 24px rgba(31, 56, 88, 0.1);
}

.illustration-base {
  width: 160px;
  height: 80px;
  border-radius: 50%;
  background: #e1ecff;
  position: relative;
}

.illustration-circle {
  position: absolute;
  top: -60px;
  left: 50%;
  transform: translateX(-50%);
  width: 90px;
  height: 90px;
  border-radius: 50%;
  background: #ffffff;
  box-shadow: 0 4px 16px rgba(31, 56, 88, 0.16);
}

.scene-section {
  margin-top: 40px;
}

.scene-title {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 16px;
}

.scene-cards {
  display: flex;
  gap: 16px;
}

.scene-card {
  flex: 1;
  background-color: #f7f9fc;
  border-radius: 8px;
  padding: 16px 20px;
}

.scene-card-title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 8px;
}

.scene-card-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.mcp-schema {
  margin-top: 10px;
  padding: 12px;
  background: #0f172a;
  color: #e2e8f0;
  border-radius: 8px;
  font-size: 12px;
  line-height: 1.6;
  overflow-x: auto;
  max-height: 300px;
  overflow-y: auto;
}

.comment-section {
  margin-top: 24px;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
}

.comment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 8px;
}

.comment-title {
  font-size: 16px;
  font-weight: 500;
}

.comment-actions :deep(.el-button) {
  margin-left: 8px;
}

.comment-list {
  margin-top: 8px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f2f5;
  transition: background-color 0.25s ease, box-shadow 0.25s ease;
}

.comment-item:last-child {
  border-bottom: none;
}

.avatar-fallback {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #22c55e;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 10px;
}

.clickable-avatar,
.avatar-fallback {
  cursor: pointer;
}

.reply-toggle {
  margin-top: 8px;
  font-size: 12px;
  color: #409eff;
  cursor: pointer;
}

.reply-toggle:hover {
  text-decoration: underline;
}

.comment-right {
  flex: 1;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.comment-actions-inline {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.action-btn {
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}

.action-btn:hover {
  color: #409eff;
}

.like-action {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #909399;
  font-size: 12px;
  transition: all 0.2s;
  user-select: none;
}

.like-action .el-icon {
  font-size: 14px;
}

.like-action:hover {
  color: #409eff;
}

.like-action.active {
  color: #409eff;
}

.comment-author {
  font-weight: 600;
  font-size: 13px;
}

.comment-date {
  color: #909399;
  font-size: 12px;
}

.comment-content {
  margin-top: 6px;
  color: #303133;
  line-height: 1.7;
  font-size: 13px;
}

.comment-reply {
  margin-top: 10px;
  padding-left: 12px;
  border-left: 3px solid #f0f2f5;
  transition: background-color 0.25s ease, box-shadow 0.25s ease;
}

.is-target-comment {
  background: rgba(59, 130, 246, 0.08);
  box-shadow: 0 0 0 1px rgba(59, 130, 246, 0.18);
  border-radius: 12px;
}

.reply-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reply-author {
  font-weight: 500;
  font-size: 12px;
}

.reply-target {
  font-size: 11px;
  color: #409eff;
  margin-left: 4px;
  font-weight: normal;
}

.reply-date {
  color: #909399;
  font-size: 12px;
}

.reply-content {
  margin-top: 6px;
  color: #303133;
  font-size: 12px;
}

.reply-target-info {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
  padding: 4px 8px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.target-author {
  color: #409eff;
  font-weight: 500;
}

.metadata-sidebar {
  width: 260px;
}

.sidebar-card {
  width: 100%;
}

.sidebar-section-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 12px;
}

.sidebar-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.sidebar-item {
  display: flex;
  align-items: flex-start;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.sidebar-index {
  display: inline-block;
  width: 20px;
  color: #f56c6c;
}

.sidebar-text {
  flex: 1;
  line-height: 1.6;
}

@media (max-width: 992px) {
  .metadata-detail {
    flex-direction: column;
    padding: 16px 20px;
    max-width: 100%;
  }

  .metadata-main {
    width: 100%;
  }

  .metadata-sidebar {
    width: 100%;
    margin-top: 16px;
  }

  .feature-wrapper {
    flex-direction: column;
  }

  .feature-right {
    width: 100%;
    margin-top: 16px;
  }

  .feature-grid {
    grid-template-columns: 1fr;
  }

  .illustration-wrapper {
    width: 100%;
    height: 180px;
  }

  .scene-cards {
    flex-direction: column;
    gap: 12px;
  }

}

@media (max-width: 768px) {
  .metadata-detail {
    margin-top: 78px;
    padding: 16px;
    border-radius: 18px;
  }

  .metadata-header,
  .comment-header {
    align-items: stretch;
    flex-direction: column;
    gap: 12px;
  }

  .tab-group {
    gap: 18px;
    overflow-x: auto;
    padding-bottom: 4px;
    scrollbar-width: none;
  }

  .tab-group::-webkit-scrollbar {
    display: none;
  }

  .tab-item {
    flex: 0 0 auto;
  }

  .apply-btn,
  .comment-actions :deep(.el-button) {
    width: 100%;
    margin-left: 0;
  }

  .comment-meta,
  .reply-meta {
    flex-wrap: wrap;
    gap: 8px;
  }

  .comment-actions-inline {
    width: 100%;
    margin-left: 0;
  }

  .comment-right {
    min-width: 0;
  }

  :deep(.el-dialog) {
    width: calc(100vw - 32px) !important;
  }
}

@media (max-width: 480px) {
  .metadata-detail {
    margin-top: 74px;
    padding: 12px;
  }

  .feature-title {
    font-size: 15px;
  }

  .scene-card {
    padding: 14px;
  }

  .comment-item {
    gap: 8px;
  }
}
</style>
