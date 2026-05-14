<template>
  <div class="post-detail">
    <section class="post-hero">
      <div>
        <span class="eyebrow">Forum Discussion</span>
        <h1>{{ post.title || '帖子详情' }}</h1>
        <div class="post-author">
          <el-avatar :size="36" :src="post.avatar" class="clickable-avatar" @click="openUserProfile(post)" />
          <div class="author-info">
            <div class="author-name">{{ post.author }}</div>
            <div class="author-date">{{ post.date }}</div>
          </div>
        </div>
      </div>

      <el-dropdown trigger="click">
        <span class="more">···</span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item>举报</el-dropdown-item>
            <el-dropdown-item>复制链接</el-dropdown-item>
            <el-dropdown-item>隐藏此内容</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </section>

    <div class="post-content">{{ post.content }}</div>

    <div v-if="post.previewImage || post.previewTitle" class="link-preview">
      <el-image
        v-if="post.previewImage"
        :src="post.previewImage"
        fit="cover"
        class="preview-image"
      />
      <div class="preview-meta">
        <div class="preview-url">{{ post.previewUrl }}</div>
        <div class="preview-title">{{ post.previewTitle }}</div>
        <div v-if="post.previewDesc" class="preview-desc">{{ post.previewDesc }}</div>
      </div>
    </div>

    <div class="post-actions">
      <button :class="['action', post.isLiked ? 'active' : '']" @click="onLike">
        {{ post.isLiked ? '已点赞' : '点赞' }} {{ likes }}
      </button>
      <button class="action" @click="emit('open-comments')">评论 {{ post.comments }}</button>
      <button class="action" @click="emit('share')">分享 {{ post.shares }}</button>
    </div>

    <div v-if="showComments" class="comment-box">
      <div class="comment-box-header">
        <div>
          <span>Comments</span>
          <h2>评论区</h2>
        </div>
        <strong>{{ comments.length }} 条讨论</strong>
      </div>

      <div v-if="replyingComment" class="reply-indicator">
        <span>正在回复 {{ replyingComment.author }}</span>
        <el-icon class="cancel-reply" @click="cancelReply"><Close /></el-icon>
      </div>

      <el-input
        v-model="commentText"
        type="textarea"
        :rows="3"
        :placeholder="replyingComment ? `回复 ${replyingComment.author}...` : '写下你的评论'"
      />

      <div class="comment-actions">
        <el-button size="small" type="primary" @click="submitComment">发布</el-button>
        <el-button size="small" @click="resetComment">清空</el-button>
      </div>

      <div class="comment-list">
        <div v-for="c in comments" :key="c.id" class="comment-item-wrapper">
          <div class="comment-item" :data-comment-id="c.id">
            <el-avatar :size="28" :src="c.avatar" class="clickable-avatar" @click="openUserProfile(c)" />
            <div class="comment-content">
              <div class="comment-meta">
                <span class="c-author">{{ c.author }}</span>
                <span class="c-date">{{ c.date }}</span>
              </div>
              <div class="c-text">{{ c.text }}</div>
              <div class="c-actions">
                <span class="a-reply" @click="onReply(c)">回复</span>
                <span :class="['a-like', c.isLiked ? 'active' : '']" @click="toggleCommentLike(c)">
                  {{ c.isLiked ? '取消点赞' : '点赞' }} {{ c.likeCount || 0 }}
                </span>
              </div>
            </div>
          </div>

          <div v-if="c.children && c.children.length > 0" class="sub-comments">
            <div
              v-for="sub in (c.isExpanded ? c.children : c.children.slice(0, 2))"
              :key="sub.id"
              class="sub-comment-item"
              :data-comment-id="sub.id"
            >
              <el-avatar :size="24" :src="sub.avatar" class="clickable-avatar" @click="openUserProfile(sub)" />
              <div class="comment-content">
                <div class="comment-meta">
                  <span class="c-author">
                    {{ sub.author }}
                    <span v-if="sub.replyTo" class="reply-to">回复 {{ sub.replyTo }}</span>
                  </span>
                  <span class="c-date">{{ sub.date }}</span>
                </div>
                <div class="c-text">{{ sub.text }}</div>
                <div class="c-actions">
                  <span class="a-reply" @click="onReply(sub)">回复</span>
                  <span :class="['a-like', sub.isLiked ? 'active' : '']" @click="toggleCommentLike(sub)">
                    {{ sub.isLiked ? '取消点赞' : '点赞' }} {{ sub.likeCount || 0 }}
                  </span>
                </div>
              </div>
            </div>

            <div
              v-if="c.children.length > 2"
              class="expand-btn"
              @click="c.isExpanded = !c.isExpanded"
            >
              {{ c.isExpanded ? '收起' : `展开剩余 ${c.children.length - 2} 条回复` }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <UserProfileDrawer
      v-model="profileVisible"
      :user="selectedUser"
      @chat="startChat"
    />
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { forumCommentAdd, forumCommentLike, forumCommentList, forumDetail, forumPostLike } from '@/http/data/forum'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import UserProfileDrawer from '@/components/UserProfileDrawer.vue'
import { ensureCurrentUserId } from '@/utils/currentUser'

defineProps({
  showComments: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['open-comments', 'share'])
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const post = ref({
  title: '',
  author: '',
  avatar: '',
  date: '',
  content: '',
  previewImage: '',
  previewUrl: '',
  previewTitle: '',
  previewDesc: '',
  likes: 0,
  isLiked: false,
  comments: 0,
  shares: 0
})

const likes = ref(0)
const commentText = ref('')
const comments = ref([])
const replyingComment = ref(null)
const profileVisible = ref(false)
const selectedUser = ref({})
const currentUserId = ref(userStore.userId || '')

const syncCurrentUserId = async () => {
  currentUserId.value = await ensureCurrentUserId(userStore)
}

const getCommentSubmitErrorMessage = (message, target = 'post') => {
  const rawMessage = String(message || '').trim()
  if (!rawMessage) {
    return '评论发布失败，请稍后再试'
  }

  if (rawMessage.includes('未上线')) {
    return '该 API 还未上线，暂时不能评论'
  }

  if (rawMessage.includes('未发布')) {
    return target === 'post' ? '该帖子尚未发布，暂时不能评论' : '当前内容未发布，暂时不能评论'
  }

  return rawMessage
}

const ensureLogin = (message) => {
  if (userStore.token) return true
  ElMessage.warning(message)
  router.push({
    path: '/Login',
    query: {
      redirect: route.fullPath
    }
  })
  return false
}

const onReply = (comment) => {
  if (!ensureLogin('请先登录后再回复评论')) return
  replyingComment.value = comment
}

const cancelReply = () => {
  replyingComment.value = null
}

const resetComment = () => {
  commentText.value = ''
  replyingComment.value = null
}

const toggleCommentLike = async (comment) => {
  if (!ensureLogin('请先登录后再点赞评论')) return

  const postId = route.params.id
  if (!postId || !comment?.id) return

  try {
    const res = await forumCommentLike({ commentId: comment.id })
    if (res && res.code === 200) {
      await getComments(postId)
    } else {
      ElMessage.error(res?.msg || '点赞操作失败')
    }
  } catch (error) {
    console.error('论坛评论点赞失败:', error)
    ElMessage.error(error?.response?.data?.msg || error?.message || '点赞操作失败，请稍后再试')
  }
}

const scrollToTargetComment = async () => {
  const targetCommentId = route.query.commentId
  if (!targetCommentId) return

  const targetInReply = comments.value.find((comment) =>
    comment.children?.some((child) => String(child.id) === String(targetCommentId))
  )
  if (targetInReply) {
    targetInReply.isExpanded = true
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

const getComments = async (postId) => {
  try {
    const res = await forumCommentList({ postId })
    if (!res || res.code !== 200) return

    const rawList = Array.isArray(res.data) ? res.data : []
    const commentMap = new Map()
    const allItems = []

    rawList.forEach((item) => {
      let avatarUrl = item.avatar || ''
      if (avatarUrl) avatarUrl = avatarUrl.replace(/`/g, '').trim()
      if (!avatarUrl) avatarUrl = 'https://via.placeholder.com/40x40.png?text=User'

      const formattedItem = {
        id: item.commentId,
        parentId: item.parentId,
      author: item.nickname || '匿名用户',
      userId: item.userId || '',
      avatar: avatarUrl,
      date: item.createTime,
        text: item.content,
        likeCount: Number(item.likeCount) || 0,
        isLiked: !!item.isLiked,
        replyTo: '',
        children: [],
        isExpanded: false
      }

      commentMap.set(item.commentId, formattedItem)
      allItems.push(formattedItem)
    })

    const rootComments = []

    const findRootParent = (item) => {
      if (!item.parentId || !commentMap.has(item.parentId)) return item
      return findRootParent(commentMap.get(item.parentId))
    }

    allItems.forEach((item) => {
      if (item.parentId && commentMap.has(item.parentId)) {
        const directParent = commentMap.get(item.parentId)
        item.replyTo = directParent.author
        const rootParent = findRootParent(item)
        rootParent.children.push(item)
      } else {
        rootComments.push(item)
      }
    })

    rootComments.sort((a, b) => new Date(b.date) - new Date(a.date))
    rootComments.forEach((root) => {
      if (root.children.length > 0) {
        root.children.sort((a, b) => new Date(a.date) - new Date(b.date))
      }
    })

    comments.value = rootComments
    await scrollToTargetComment()
  } catch (error) {
    console.error('获取评论列表失败:', error)
  }
}

const getDetail = async () => {
  const id = route.params.id
  if (!id) return

  try {
    const res = await forumDetail({ postId: id })
    if (!res || res.code !== 200) return

    const data = res.data || {}
    post.value = {
      author: data.nickname || data.username || '匿名用户',
      userId: data.userId || '',
      avatar: data.avatar || 'https://via.placeholder.com/80x80.png?text=User',
      date: data.createTime || '刚刚',
      content: data.content || '',
      title: data.title || '',
      previewImage: data.postImg || '',
      previewUrl: data.previewUrl || '',
      previewTitle: data.previewTitle || '',
      previewDesc: data.previewDesc || '',
      likes: data.likeCount || 0,
      isLiked: !!data.isLiked,
      comments: data.commentCount || 0,
      shares: data.shareCount || 0
    }

    likes.value = post.value.likes
    getComments(id)
  } catch (error) {
    console.error('获取帖子详情失败:', error)
  }
}

const onLike = () => {
  if (!ensureLogin('请先登录后再点赞帖子')) return

  const postId = route.params.id
  if (!postId) return

  forumPostLike({ postId })
    .then((res) => {
      if (res && res.code === 200) {
        getDetail()
      } else {
        ElMessage.error(res?.msg || '帖子点赞失败')
      }
    })
    .catch((error) => {
      console.error('帖子点赞失败:', error)
      ElMessage.error(error?.response?.data?.msg || error?.message || '帖子点赞失败，请稍后再试')
    })
}

const openUserProfile = (user) => {
  if (!ensureLogin('请先登录后再查看用户主页')) return

  selectedUser.value = {
    userId: user.userId || '',
    nickname: user.author || '社区开发者',
    avatar: user.avatar || '',
    signature: user.text || post.value.previewDesc || '这位开发者正在分享观点与经验。',
    source: user.text ? '论坛评论用户' : '帖子作者',
    tags: [post.value.title ? '参与讨论' : '', user.replyTo ? '评论回复中' : '社区交流'].filter(Boolean)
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

const submitComment = async () => {
  if (!ensureLogin('请先登录后再发表评论')) return
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  const postId = route.params.id
  if (!postId) return

  try {
    const res = await forumCommentAdd({
      postId,
      content: commentText.value.trim(),
      parentId: replyingComment.value ? replyingComment.value.id : ''
    })

    if (res && res.code === 200) {
      ElMessage.success('发布成功')
      commentText.value = ''
      replyingComment.value = null
      getComments(postId)
    } else {
      ElMessage.error(getCommentSubmitErrorMessage(res?.msg, 'post'))
    }
  } catch (error) {
    console.error('发布评论失败:', error)
    ElMessage.error(getCommentSubmitErrorMessage(error?.response?.data?.msg || error?.message, 'post'))
  }
}

onMounted(() => {
  syncCurrentUserId()
  getDetail()
})
</script>

<style scoped>
.post-detail {
  --bg-soft: linear-gradient(145deg, #f8fafc 0%, #ffffff 48%, #f3f7ff 100%);
  --line-soft: #e8edf5;
  --text-main: #1f2937;
  --text-sub: #6b7280;
  --brand: #2563eb;
  --brand-dark: #1d4ed8;

  max-width: 1200px;
  margin: 90px auto 0;
  padding: 24px;
  min-height: calc(100vh - 140px);
  background: var(--bg-soft);
  border: 1px solid var(--line-soft);
  border-radius: 24px;
  box-shadow: 0 18px 50px rgba(25, 34, 56, 0.08);
}

.post-hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 16px;
  padding: 22px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.12), transparent 40%),
    rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.eyebrow {
  display: inline-block;
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--brand);
  font-weight: 700;
}

.post-hero h1 {
  margin: 8px 0 14px;
  font-size: 30px;
  line-height: 1.3;
  color: var(--text-main);
}

.post-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.clickable-avatar {
  cursor: pointer;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-main);
  line-height: 1.35;
}

.author-date {
  font-size: 12px;
  letter-spacing: 0.2px;
  color: #7a8699;
  line-height: 1.4;
}

.more {
  display: inline-block;
  padding: 6px 10px;
  color: #64748b;
  font-size: 18px;
  line-height: 1;
  border: 1px solid #e2e8f2;
  border-radius: 10px;
  background: #f8fbff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.more:hover {
  color: var(--brand);
  border-color: #cfe0fb;
  background: #edf4ff;
}

.post-content {
  margin-top: 12px;
  padding: 22px;
  font-size: 16px;
  color: #374151;
  line-height: 1.8;
  white-space: pre-wrap;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  box-shadow: 0 8px 18px rgba(31, 41, 55, 0.06);
}

.link-preview {
  margin-top: 16px;
  overflow: hidden;
  border: 1px solid #e5ebf4;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 8px 18px rgba(31, 41, 55, 0.08);
}

.preview-image {
  width: 100%;
  height: 340px;
  object-fit: cover;
}

.preview-meta {
  padding: 13px 14px;
  background: #f9fbff;
}

.preview-url {
  font-size: 12px;
  color: #64748b;
  line-height: 1.4;
}

.preview-title {
  margin-top: 6px;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text-main);
}

.preview-desc {
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-sub);
}

.post-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  padding: 2px;
}

.action {
  appearance: none;
  border: 1px solid #e0e7f1;
  background: #eef2f8;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.2;
  color: #334155;
  cursor: pointer;
  padding: 7px 12px;
  border-radius: 999px;
  transition: all 0.2s ease;
}

.action:hover {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
  transform: translateY(-1px);
}

.comment-box {
  margin-top: 18px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  backdrop-filter: blur(5px);
}

.comment-box-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.comment-box-header span {
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.04em;
  color: #7a8699;
}

.comment-box-header h2 {
  margin: 2px 0 0;
  font-size: 18px;
  line-height: 1.4;
  color: var(--text-main);
}

.comment-box-header strong {
  flex: 0 0 auto;
  padding: 6px 12px;
  font-size: 13px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
}

.reply-indicator {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  color: #64748b;
  font-size: 12px;
  border: 1px solid #dde6f3;
  border-bottom: none;
  border-radius: 10px 10px 0 0;
  background: #f6f9ff;
}

.comment-box :deep(.el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #d9e1ef inset;
  transition: box-shadow 0.22s ease;
}

.comment-box :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25) inset;
}

.cancel-reply {
  cursor: pointer;
  font-size: 14px;
}

.cancel-reply:hover {
  color: #ef4444;
}

.comment-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.comment-list {
  margin-top: 12px;
}

.comment-item-wrapper {
  margin-top: 6px;
}

.comment-item {
  display: flex;
  gap: 11px;
  padding: 12px 10px;
  border: 1px solid #edf2f8;
  border-radius: 12px;
  background: #ffffff;
  transition: transform 0.2s ease, background-color 0.2s ease;
}

.comment-item:hover {
  background: #f8fbff;
  transform: translateY(-1px);
}

.is-target-comment {
  background: rgba(59, 130, 246, 0.1);
  box-shadow: 0 0 0 1px rgba(59, 130, 246, 0.18);
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  gap: 8px;
  font-size: 12px;
  line-height: 1.4;
  color: var(--text-sub);
}

.c-author {
  color: var(--text-main);
  font-size: 13px;
  font-weight: 500;
}

.c-text {
  margin-top: 4px;
  font-size: 14px;
  color: #374151;
  line-height: 1.7;
  white-space: pre-wrap;
}

.c-actions {
  margin-top: 6px;
  display: flex;
  gap: 12px;
}

.a-reply {
  font-size: 12px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
}

.a-reply:hover {
  color: var(--brand);
}

.a-like {
  font-size: 12px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  transition: color 0.2s ease;
}

.a-like:hover {
  color: var(--brand);
}

.a-like.active {
  color: #2563eb;
}

.reply-to {
  margin-left: 6px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.4;
  font-weight: 400;
}

.sub-comments {
  margin-top: 10px;
  margin-left: 40px;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e7edf6;
  background: #f8fbff;
}

.sub-comment-item {
  display: flex;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #edf2f8;
}

.sub-comment-item.is-target-comment {
  padding: 8px 10px;
  border-radius: 10px;
}

.sub-comment-item:last-child {
  border-bottom: none;
}

.expand-btn {
  margin-top: 8px;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.4;
  color: var(--brand);
  cursor: pointer;
  user-select: none;
}

.expand-btn:hover {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .post-detail {
    padding: 18px;
    border-radius: 18px;
  }

  .post-hero {
    padding: 18px;
    flex-direction: column;
  }

  .post-hero h1 {
    font-size: 24px;
  }

  .preview-image {
    height: 220px;
  }

  .post-content {
    padding: 14px;
    font-size: 15px;
  }

  .comment-box {
    padding: 12px;
  }

  .comment-box-header,
  .comment-meta {
    align-items: flex-start;
    flex-direction: column;
  }

  .comment-box-header strong {
    align-self: flex-start;
  }

  .comment-actions,
  .c-actions {
    flex-wrap: wrap;
  }

  .comment-item,
  .sub-comment-item {
    gap: 8px;
  }

  .sub-comments {
    margin-left: 18px;
    padding: 10px;
  }

  .post-actions {
    flex-wrap: wrap;
  }
}

@media (max-width: 480px) {
  .post-detail {
    padding: 14px;
  }

  .preview-image {
    height: 180px;
  }

  .comment-item {
    padding: 10px 8px;
  }

  .sub-comments {
    margin-left: 10px;
  }
}
</style>
