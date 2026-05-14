<template>
  <div class="forum-page">
    <section class="forum-hero">
      <div class="hero-copy">
        <span class="eyebrow">Developer Community</span>
        <h1>交流接口设计，沉淀开发经验</h1>
        <p>
          在这里分享 API 接入实践、鉴权方案、发布经验和开发思路，让每一次讨论都成为平台里的知识资产。
        </p>
      </div>
      <div class="hero-stats">
        <div class="stat-card">
          <strong>{{ total }}</strong>
          <span>当前帖子</span>
        </div>
        <div class="stat-card">
          <strong>{{ topics.length }}</strong>
          <span>讨论分类</span>
        </div>
        <div class="stat-card stat-card-channel">
          <strong>{{ activeCategoryName }}</strong>
          <span>当前频道</span>
        </div>
      </div>
    </section>

    <div class="forum-header">
      <div class="tabs">
        <div class="search-wrap">
          <el-input
            v-model="inputData"
            class="search-input"
            placeholder="搜索帖子"
            :suffix-icon="Search"
            @change="getPosts"
            @keydown.enter="getPosts"
          />
        </div>
      </div>

      <div class="topics">
        <span
          v-for="t in topics"
          :key="t.categoryId"
          :class="['topic', t.categoryId === activeCategoryId ? 'active' : '']"
          @click="handleTopicClick(t)"
        >
          {{ t.categoryName }}
        </span>
      </div>
    </div>

    <div class="forum-body">
      <div class="list">
        <el-empty v-if="!pagedList.length" description="暂无帖子，换个关键词或分类试试" />
        <div
          v-else
          v-for="item in pagedList"
          :key="item.id"
          class="list-item"
          @click="goDetail(item)"
        >
          <div class="item-left">
            <div class="item-author">
              <el-avatar :size="24" :src="item.authorAvatar" class="clickable-avatar" @click.stop="openUserProfile(item)" />
              <span class="author-name">{{ item.author }}</span>
              <span v-if="item.authorBadge" class="author-badge">{{ item.authorBadge }}</span>
            </div>

            <div class="item-title">{{ item.title }}</div>
            <div class="item-desc">{{ item.desc }}</div>

            <div class="item-meta">
              <span>阅读 {{ item.views }}</span>
              <span :class="['meta-like', item.isLiked ? 'active' : '']">
                {{ item.isLiked ? '已点赞' : '点赞' }} {{ item.likes }}
              </span>
              <span>评论 {{ item.comments }}</span>
            </div>
          </div>

          <img v-if="item.cover" :src="item.cover" class="item-cover" alt="cover" />
        </div>

        <el-pagination
          v-if="total > pageSize"
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="onPageChange"
          class="pagination"
        />
      </div>
    </div>

    <el-button
      type="primary"
      class="publish-fab"
      :icon="Plus"
      circle
      @click="handlePublish"
    >
      发布
    </el-button>

    <UserProfileDrawer
      v-model="profileVisible"
      :user="selectedUser"
      @chat="startChat"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ApiForumCategoryList, forumList, forumSearch } from '@/http/data/forum'
import UserProfileDrawer from '@/components/UserProfileDrawer.vue'
import { useUserStore } from '@/store/user'
import { ensureCurrentUserId } from '@/utils/currentUser'

const activeCategoryId = ref('')
const inputData = ref('')
const router = useRouter()
const userStore = useUserStore()
const profileVisible = ref(false)
const selectedUser = ref({})
const currentUserId = ref(userStore.userId || '')

const handlePublish = () => {
  router.push('/Publish')
}

const topics = ref([{ categoryName: '全部', categoryId: '' }])
const list = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const activeCategoryName = computed(() => {
  return topics.value.find((item) => item.categoryId === activeCategoryId.value)?.categoryName || '全部'
})

const syncCurrentUserId = async () => {
  currentUserId.value = await ensureCurrentUserId(userStore)
}

const getTopics = async () => {
  try {
    const res = await ApiForumCategoryList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      const sortedData = res.data.sort((a, b) => (a.sort || 0) - (b.sort || 0))
      const categories = sortedData.map((item) => ({
        categoryName: item.categoryName,
        categoryId: item.categoryId
      }))
      topics.value = [{ categoryName: '全部', categoryId: '' }, ...categories]
    }
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const getPosts = async () => {
  try {
    let res

    if (inputData.value && inputData.value.trim()) {
      res = await forumSearch({ title: inputData.value.trim() })
    } else {
      const params = { categoryId: activeCategoryId.value || undefined }
      res = await forumList(params)
    }

    if (res && res.code === 200) {
      const rawList = Array.isArray(res.data) ? res.data : []
      list.value = rawList.map((item) => ({
        id: item.postId || item.id,
        userId: item.userId || '',
        author: item.nickname || item.username || '匿名用户',
        authorAvatar: item.avatar || 'https://via.placeholder.com/48x48.png?text=User',
        authorBadge: item.badge || '',
        title: item.title || '',
        desc:
          item.postIntro ||
          (item.content
            ? item.content.replace(/<[^>]+>/g, '').slice(0, 120) + '...'
            : ''),
        views: item.viewCount || 0,
        likes: item.likeCount || 0,
        isLiked: !!item.isLiked,
        comments: item.commentCount || 0,
        cover: item.postImg || item.cover || '',
        topic: item.categoryName || ''
      }))
      total.value = Number(res.total) || list.value.length
      currentPage.value = 1
    } else {
      list.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取帖子失败:', error)
    list.value = []
    total.value = 0
  }
}

const handleTopicClick = (topic) => {
  inputData.value = ''
  activeCategoryId.value = topic.categoryId
  currentPage.value = 1
  getPosts()
}

const pagedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return list.value.slice(start, start + pageSize)
})

const onPageChange = (p) => {
  currentPage.value = p
}

const goDetail = (item) => {
  router.push(`/Forum/${item.id}`)
}

const openUserProfile = (item) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再查看用户主页')
    router.push({
      path: '/Login',
      query: {
        redirect: router.currentRoute.value.fullPath
      }
    })
    return
  }

  selectedUser.value = {
    userId: item.userId,
    nickname: item.author,
    avatar: item.authorAvatar,
    signature: item.desc || '这位开发者正在分享自己的经验与思路。',
    source: '论坛作者',
    tags: [item.topic || '论坛交流', item.authorBadge || '活跃用户'].filter(Boolean)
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

onMounted(() => {
  syncCurrentUserId()
  getTopics()
  getPosts()
})
</script>

<style scoped>
.forum-page {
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

.forum-hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 24px 12px 24px;
  margin-bottom: 18px;
  min-height: 170px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.12), transparent 40%),
    rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.hero-copy {
  max-width: 660px;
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

.hero-copy h1 {
  margin: 8px 0 8px;
  font-size: 32px;
  line-height: 1.25;
  color: var(--text-main);
}

.hero-copy p {
  margin: 0;
  font-size: 14px;
  line-height: 1.75;
  color: var(--text-sub);
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  min-width: 360px;
  align-self: flex-start;
  width: min(450px, 100%);
}

.stat-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 16px;
  min-height: 86px;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stat-card-channel strong {
  font-size: 16px;
  line-height: 1.45;
  white-space: normal;
  word-break: break-word;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.stat-card span {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.4;
  color: var(--text-sub);
}

.forum-header {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.tabs {
  display: flex;
}

.search-wrap {
  width: min(520px, 100%);
}

:deep(.search-input .el-input__wrapper) {
  height: 46px;
  border-radius: 14px;
  box-shadow: 0 0 0 1px #d9e1ef inset;
  transition: box-shadow 0.25s ease, transform 0.25s ease;
}

:deep(.search-input .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c8d4ea inset;
}

:deep(.search-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25) inset;
  transform: translateY(-1px);
}

.topics {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.topic {
  padding: 6px 12px;
  font-size: 13px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.22s ease;
}

.topic:hover {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
}

.topic.active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(120deg, #2563eb, #1d4ed8);
  border-color: #1d4ed8;
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.25);
}

.forum-body {
  display: block;
}

.list {
  padding: 8px 16px 20px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  backdrop-filter: blur(5px);
}

.list-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 12px;
  margin-top: 6px;
  border: 1px solid transparent;
  border-radius: 14px;
  cursor: pointer;
  transition: transform 0.22s ease, background-color 0.22s ease;
}

.list-item:hover {
  border-color: #e5ebf4;
  background: #f8fbff;
  transform: translateY(-2px);
  box-shadow: 0 10px 22px rgba(31, 41, 55, 0.08);
}

.item-left {
  flex: 1;
  min-width: 0;
}

.item-author {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-sub);
}

.author-name {
  font-size: 13px;
  line-height: 1.4;
}

.clickable-avatar {
  cursor: pointer;
}

.author-badge {
  font-size: 12px;
  line-height: 1.4;
  color: #8b95a7;
}

.item-title {
  margin-top: 6px;
  font-size: 18px;
  font-weight: 600;
  line-height: 1.45;
  color: var(--text-main);
}

.item-desc {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.item-meta {
  display: flex;
  gap: 18px;
  margin-top: 10px;
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.2px;
  color: #7a8699;
}

.meta-like.active {
  color: #2563eb;
  font-weight: 600;
}

.item-cover {
  width: 168px;
  height: 106px;
  border-radius: 12px;
  border: 1px solid #e4eaf3;
  object-fit: cover;
  box-shadow: 0 10px 22px rgba(31, 41, 55, 0.12);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}

.publish-fab {
  position: fixed;
  right: 40px;
  bottom: 40px;
  width: 60px;
  height: 60px;
  font-size: 22px;
  background: linear-gradient(120deg, #2563eb, #1d4ed8);
  border: none;
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.35);
  z-index: 100;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.publish-fab:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 16px 30px rgba(37, 99, 235, 0.45);
}

:deep(.publish-fab .el-icon) {
  margin-bottom: 2px;
  font-size: 20px;
}

.publish-fab :deep(span) {
  font-size: 12px;
  margin-left: 0 !important;
}

@media (max-width: 992px) {
  .forum-page {
    padding: 18px;
    border-radius: 18px;
  }

  .forum-hero {
    flex-direction: column;
  }

  .hero-stats {
    min-width: 0;
  }

  .item-cover {
    width: 136px;
    height: 90px;
  }
}

@media (max-width: 768px) {
  .forum-hero {
    padding: 18px;
  }

  .hero-copy h1 {
    font-size: 26px;
  }

  .hero-stats {
    grid-template-columns: 1fr;
  }

  .list {
    padding: 4px 10px 16px;
  }

  .list-item {
    flex-direction: column;
    gap: 12px;
    padding: 14px 4px;
  }

  .item-title {
    font-size: 16px;
    line-height: 1.45;
  }

  .item-desc {
    font-size: 13px;
    line-height: 1.6;
  }

  .item-cover {
    width: 100%;
    height: 176px;
  }

  .publish-fab {
    right: 18px;
    bottom: 18px;
    width: 52px;
    height: 52px;
  }

  .publish-fab :deep(span) {
    display: none;
  }

  .topics {
    flex-wrap: nowrap;
    overflow-x: auto;
    padding-bottom: 4px;
    scrollbar-width: none;
  }

  .topics::-webkit-scrollbar {
    display: none;
  }

  .topic {
    flex: 0 0 auto;
  }
}

@media (max-width: 480px) {
  .forum-page {
    padding: 14px;
  }

  .forum-hero,
  .search-box,
  .list {
    border-radius: 16px;
  }

  .hero-copy h1 {
    font-size: 22px;
  }

  .item-cover {
    height: 148px;
  }

  .item-meta {
    gap: 10px;
  }
}
</style>
