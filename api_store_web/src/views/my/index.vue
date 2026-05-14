<template>
  <div class="profile-page" v-loading="loading">
    <section class="profile-hero">
      <div class="profile-main">
        <el-avatar :size="84" :src="user.avatar" class="profile-avatar" />
        <div class="profile-copy">
          <div class="profile-eyebrow">Developer Workspace</div>
          <h1>{{ user.name }}</h1>
          <p>{{ user.bio }}</p>
          <div class="profile-tags">
            <span v-for="tag in user.tags" :key="tag">{{ tag }}</span>
          </div>
        </div>
      </div>

      <div class="profile-actions">
        <el-button type="primary" round :icon="Edit" @click="openEditDialog">编辑资料</el-button>
        <el-button round :icon="Plus" @click="goPublish">发布内容</el-button>
      </div>
    </section>

    <section class="stats-grid">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <div class="stat-icon">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div>
          <strong>{{ item.value }}</strong>
          <span>{{ item.label }}</span>
        </div>
      </div>
    </section>

    <section class="profile-layout">
      <aside class="profile-sidebar">
        <div
          v-for="nav in navItems"
          :key="nav.key"
          :class="['nav-item', activeSection === nav.key ? 'active' : '']"
          @click="scrollToSection(nav.key)"
        >
          <el-icon><component :is="nav.icon" /></el-icon>
          <span>{{ nav.label }}</span>
        </div>
      </aside>

      <main class="profile-content">
        <section class="content-card" id="profile-info" data-section="profile">
          <div class="section-heading">
            <div>
              <span>Profile</span>
              <h2>我的资料</h2>
            </div>
            <button class="ghost-action" @click="openEditDialog">完善信息</button>
          </div>

          <div class="info-grid">
            <div v-for="item in profileInfo" :key="item.label" class="info-item">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </section>

        <section class="content-card" id="my-api" data-section="api">
          <div class="section-heading">
            <div>
              <span>API Library</span>
              <h2>我的 API</h2>
            </div>
            <button class="ghost-action" @click="goPublish">新建 API</button>
          </div>

          <el-empty v-if="!myApis.length" description="还没有发布 API" />
          <div v-else class="api-list">
            <article v-for="api in myApis" :key="api.id" class="api-item">
              <div class="item-left">
                <div class="item-topline">
                  <span class="item-pill">{{ api.status }}</span>
                  <span class="item-substatus">审核：{{ api.auditStatus }}</span>
                </div>
                <h3>{{ api.name }}</h3>
                <p>{{ api.desc }}</p>
                <div class="item-meta">
                  <span>{{ api.priceText }}</span>
                  <span>调用 {{ api.calls }}</span>
                  <span>订阅 {{ api.stars }}</span>
                  <span>评论 {{ api.comments }}</span>
                  <span>更新 {{ api.updated }}</span>
                </div>
              </div>
              <button class="detail-action" @click="goApiManage(api)">管理</button>
            </article>
          </div>
        </section>

        <section class="content-card" id="my-posts" data-section="posts">
          <div class="section-heading">
            <div>
              <span>Community</span>
              <h2>我的帖子</h2>
            </div>
            <button class="ghost-action" @click="goForum">去论坛</button>
          </div>

          <el-empty v-if="!myPosts.length" description="还没有发布帖子" />
          <div v-else class="post-list">
            <article v-for="post in myPosts" :key="post.id" class="post-item">
              <div>
                <div class="item-topline">
                  <span class="item-pill">{{ post.status }}</span>
                  <span class="item-substatus">审核：{{ post.auditStatus }}</span>
                </div>
                <h3>{{ post.title }}</h3>
                <p>{{ post.desc }}</p>
                <div class="item-meta">
                  <span>阅读 {{ post.views }}</span>
                  <span>点赞 {{ post.likes }}</span>
                  <span>评论 {{ post.comments }}</span>
                </div>
              </div>
              <div class="item-side">
                <span class="post-date">{{ post.date }}</span>
                <button class="detail-action" @click="goPostManage(post)">管理</button>
              </div>
            </article>
          </div>
        </section>
      </main>

      <aside class="activity-panel">
        <section class="mini-card" id="my-subscriptions" data-section="subscriptions">
          <div class="mini-heading">
            <h2>我的订阅</h2>
            <span>{{ subscriptions.length }} 项</span>
          </div>
          <el-empty v-if="!subscriptions.length" description="暂无订阅" :image-size="72" />
          <div v-else class="subscription-list">
            <div v-for="item in subscriptions" :key="item.id" class="subscription-item">
              <div>
                <strong>{{ item.name }}</strong>
                <span>{{ item.plan }}</span>
              </div>
              <em>{{ item.expire }}</em>
            </div>
          </div>
        </section>

        <section class="mini-card" id="my-comments" data-section="comments">
          <div class="mini-heading">
            <h2>我的评论</h2>
            <span>最近动态</span>
          </div>
          <el-empty v-if="!myComments.length" description="暂无评论" :image-size="72" />
          <div v-else class="comment-list">
            <div v-for="item in myComments" :key="item.id" class="comment-item" @click="goCommentTarget(item)">
              <p>{{ item.text }}</p>
              <span>{{ item.target }} · {{ item.time }} · 点赞 {{ item.likes }}</span>
            </div>
          </div>
        </section>
      </aside>
    </section>

    <el-dialog
      v-model="editDialogVisible"
      title="编辑我的资料"
      width="640px"
      class="profile-dialog"
    >
      <el-form label-position="top" class="profile-form">
        <div class="form-grid">
          <el-form-item label="昵称">
            <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="头像">
            <div class="avatar-upload">
              <el-avatar :size="72" :src="editForm.avatar || user.avatar" />
              <el-upload
                :show-file-list="false"
                :before-upload="handleAvatarUpload"
                accept="image/png,image/jpeg,image/jpg,image/gif"
              >
                <el-button size="small" :loading="avatarUploading" type="primary">
                  选择图片
                </el-button>
              </el-upload>
              <span class="upload-tip">支持 JPG/PNG/GIF，建议不超过 2M</span>
            </div>
          </el-form-item>
        </div>

        <el-form-item label="个性签名">
          <el-input
            v-model="editForm.signature"
            type="textarea"
            :rows="3"
            placeholder="介绍一下你的技术方向或正在做的事情"
          />
        </el-form-item>

        <div class="form-grid">
          <el-form-item label="性别">
            <el-select v-model="editForm.gender" placeholder="请选择性别">
              <el-option label="男" value="1" />
              <el-option label="女" value="2" />
              <el-option label="保密" value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="editForm.phone" placeholder="请输入手机号" />
          </el-form-item>
        </div>

        <div class="form-grid">
          <el-form-item label="邮箱">
            <el-input v-model="editForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="毕业院校">
            <el-input v-model="editForm.college" placeholder="请输入毕业院校" />
          </el-form-item>
        </div>

        <el-form-item label="学历">
          <el-input v-model="editForm.education" placeholder="请输入学历" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitProfile">保存资料</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound,
  Collection,
  Connection,
  DataAnalysis,
  Edit,
  Plus,
  Star,
  Tickets,
  User
} from '@element-plus/icons-vue'
import {
  getMyApiList,
  getMyCommentList,
  getMyPostList,
  getUserCenterStat,
  getUserProfile,
  updateUserProfile,
  updateAvatar
} from '@/http/data/usercenter'
import { getSubscribeList } from '@/http/data/subscribe'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const activeSection = ref('overview')
const editDialogVisible = ref(false)
const loading = ref(false)
const saving = ref(false)
const avatarUploading = ref(false)
const centerStat = reactive({
  apiCount: 0,
  postCount: 0,
  subscribeCount: 0,
  commentCount: 0
})
const myApis = ref([])
const myPosts = ref([])
const subscriptions = ref([])
const myComments = ref([])

const fallbackAvatar = 'https://via.placeholder.com/160x160.png?text=API'
const user = reactive({
  userId: '',
  account: '',
  realName: '',
  name: 'API 创作者',
  avatar: fallbackAvatar,
  bio: '专注于开放接口、数据服务和开发者工具，正在把常用能力沉淀成更易复用的 API。',
  gender: '0',
  phone: '',
  email: '',
  college: '',
  education: '',
  createTime: '',
  tags: ['接口开发', '数据服务', '社区贡献者']
})

const editForm = reactive({
  nickname: '',
  avatar: '',
  signature: '',
  gender: '0',
  phone: '',
  email: '',
  college: '',
  education: ''
})

const stats = computed(() => [
  { label: '发布 API', value: centerStat.apiCount, icon: Connection },
  { label: '发布帖子', value: centerStat.postCount, icon: ChatDotRound },
  { label: '订阅服务', value: centerStat.subscribeCount, icon: Tickets },
  { label: '发表评论', value: centerStat.commentCount, icon: Star }
])

const navItems = [
  { key: 'overview', label: '个人中心', icon: DataAnalysis },
  { key: 'profile', label: '我的资料', icon: User },
  { key: 'api', label: '我的 API', icon: Connection },
  { key: 'posts', label: '我的帖子', icon: ChatDotRound },
  { key: 'subscriptions', label: '我的订阅', icon: Tickets },
  { key: 'comments', label: '我的评论', icon: Collection }
]

const profileInfo = computed(() => [
  { label: '账号', value: user.account || '未设置' },
  { label: '姓名', value: user.realName || '未设置' },
  { label: '邮箱', value: user.email || '未设置' },
  { label: '手机号', value: user.phone || '未设置' },
  { label: '毕业院校', value: user.college || '未设置' },
  { label: '学历', value: user.education || '未设置' },
  { label: '性别', value: formatGender(user.gender) },
  { label: '加入时间', value: user.createTime || '未设置' }
])

const formatGender = (gender) => {
  if (gender === '1') return '男'
  if (gender === '2') return '女'
  return '保密'
}

const formatAuditStatus = (status) => {
  const map = {
    0: '待审核',
    1: '已通过',
    2: '已驳回'
  }
  return map[Number(status)] || '未知审核'
}

const formatPublishStatus = (status) => {
  const map = {
    0: '待审核',
    1: '已上架',
    2: '已下架'
  }
  return map[Number(status)] || '状态未知'
}

const formatSubscribeStatus = (status) => {
  return Number(status) === 1 ? '有效订阅' : '已过期'
}

const formatApiPrice = (freeFlag, price) => {
  if (Number(freeFlag) === 1) return '免费'
  return `¥${Number(price || 0).toFixed(2)}`
}

const formatCommentType = (type) => {
  return Number(type) === 1 ? 'API 评论' : '帖子评论'
}

const formatDate = (value) => {
  if (!value) return '未知时间'
  return String(value).slice(0, 10)
}

const syncEditForm = () => {
  editForm.nickname = user.name || ''
  editForm.avatar = user.avatar === fallbackAvatar ? '' : user.avatar
  editForm.signature = user.bio || ''
  editForm.gender = user.gender || '0'
  editForm.phone = user.phone || ''
  editForm.email = user.email || ''
  editForm.college = user.college || ''
  editForm.education = user.education || ''
}

const applyProfile = (data) => {
  user.userId = data.userId || ''
  user.account = data.account || userStore.account || ''
  user.realName = data.name || ''
  user.name = data.nickname || data.name || userStore.username || 'API 创作者'
  user.avatar = data.avatar || fallbackAvatar
  user.bio = data.signature || '这位开发者还没有留下个性签名。'
  user.gender = data.gender || '0'
  user.phone = data.phone || ''
  user.email = data.email || userStore.email || ''
  user.college = data.college || ''
  user.education = data.education || ''
  user.createTime = data.createTime || ''
  user.tags = [
    data.education || '开发者',
    data.college || '校园创作者',
    data.signature ? '活跃用户' : '正在完善资料'
  ]
}

const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getUserProfile()
    if (res && res.code === 200 && res.data) {
      applyProfile(res.data)
      syncEditForm()
    } else {
      ElMessage.warning(res?.msg || '获取个人资料失败')
    }
  } catch (error) {
    console.error('获取个人资料失败:', error)
    ElMessage.error('获取个人资料失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

const loadCenterStat = async () => {
  try {
    const res = await getUserCenterStat()
    if (res && res.code === 200 && res.data) {
      centerStat.apiCount = Number(res.data.apiCount) || 0
      centerStat.postCount = Number(res.data.postCount) || 0
      centerStat.subscribeCount = Number(res.data.subscribeCount) || 0
      centerStat.commentCount = Number(res.data.commentCount) || 0
    } else {
      ElMessage.warning(res?.msg || '获取个人中心统计失败')
    }
  } catch (error) {
    console.error('获取个人中心统计失败:', error)
  }
}

const loadMyApis = async () => {
  try {
    const res = await getMyApiList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      myApis.value = res.data.map((item) => ({
        id: item.apiId,
        name: item.apiName || '未命名 API',
        status: formatPublishStatus(item.status),
        auditStatus: formatAuditStatus(item.auditStatus),
        desc: item.shortDesc || '暂无简介',
        priceText: formatApiPrice(item.freeFlag, item.price),
        calls: item.callCount || 0,
        stars: item.subscribeCount || 0,
        comments: item.commentCount || 0,
        updated: formatDate(item.createTime),
        auditOpinion: item.auditOpinion || '',
        rawStatus: item.status,
        rawAuditStatus: item.auditStatus,
        publishId: item.publishId || ''
      }))
    }
  } catch (error) {
    console.error('获取我的 API 列表失败:', error)
  }
}

const loadMyPosts = async () => {
  try {
    const res = await getMyPostList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      myPosts.value = res.data.map((item) => ({
        id: item.postId,
        title: item.title || '未命名帖子',
        desc: item.postIntro || '暂无简介',
        status: formatPublishStatus(item.status),
        auditStatus: formatAuditStatus(item.auditStatus),
        views: item.viewCount || 0,
        likes: item.likeCount || 0,
        comments: item.commentCount || 0,
        date: formatDate(item.createTime),
        auditOpinion: item.auditOpinion || '',
        rawStatus: item.status,
        rawAuditStatus: item.auditStatus,
        publishId: item.publishId || ''
      }))
    }
  } catch (error) {
    console.error('获取我的帖子列表失败:', error)
  }
}

const loadMySubscriptions = async () => {
  try {
    const res = await getSubscribeList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      subscriptions.value = res.data.map((item) => ({
        id: item.subscribeId,
        name: item.apiName || '未命名 API',
        plan: item.shortDesc || formatSubscribeStatus(item.status),
        expire: `${formatSubscribeStatus(item.status)} · ${formatDate(item.expireTime)}`,
        subscribeTime: formatDate(item.subscribeTime)
      }))
    }
  } catch (error) {
    console.error('获取我的订阅列表失败:', error)
  }
}

const loadMyComments = async () => {
  try {
    const res = await getMyCommentList()
    if (res && res.code === 200 && Array.isArray(res.data)) {
      myComments.value = res.data.map((item) => ({
        id: item.commentId,
        type: item.type,
        targetId: item.targetId,
        text: item.content || '暂无评论内容',
        target: `${formatCommentType(item.type)} · ${item.targetTitle || '未知目标'}`,
        time: formatDate(item.createTime),
        likes: item.likeCount || 0,
        status: item.status
      }))
    }
  } catch (error) {
    console.error('获取我的评论列表失败:', error)
  }
}

const openEditDialog = () => {
  syncEditForm()
  editDialogVisible.value = true
}

const handleAvatarUpload = async (file) => {
  avatarUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await updateAvatar(formData)
    if (res && res.code === 200 && res.data) {
      editForm.avatar = res.data
      user.avatar = res.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res?.msg || '头像上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败，请稍后再试')
  } finally {
    avatarUploading.value = false
  }
  return false
}

const submitProfile = async () => {
  saving.value = true
  try {
    const payload = {
      nickname: editForm.nickname,
      avatar: editForm.avatar,
      signature: editForm.signature,
      gender: editForm.gender,
      phone: editForm.phone,
      email: editForm.email,
      college: editForm.college,
      education: editForm.education
    }
    const res = await updateUserProfile(payload)
    if (res && res.code === 200) {
      ElMessage.success('资料更新成功')
      editDialogVisible.value = false
      await loadProfile()
    } else {
      ElMessage.error(res?.msg || '资料更新失败')
    }
  } catch (error) {
    console.error('资料更新失败:', error)
    ElMessage.error('资料更新失败，请稍后再试')
  } finally {
    saving.value = false
  }
}

const goPublish = () => {
  router.push('/Publish')
}

const goForum = () => {
  router.push('/Forum')
}

const goApiManage = (api) => {
  router.push({
    path: `/My/api/${api.id}`,
    query: {
      status: api.rawStatus,
      auditStatus: api.rawAuditStatus,
      publishId: api.publishId
    }
  })
}

const goPostManage = (post) => {
  router.push({
    path: `/My/post/${post.id}`,
    query: {
      status: post.rawStatus,
      auditStatus: post.rawAuditStatus,
      publishId: post.publishId
    }
  })
}

const goCommentTarget = (comment) => {
  if (!comment?.targetId || !comment?.id) return

  router.push({
    path: Number(comment.type) === 1 ? `/Producation/${comment.targetId}` : `/Forum/${comment.targetId}`,
    query: {
      commentId: comment.id
    }
  })
}

const sectionMap = {
  overview: '.profile-hero',
  profile: '#profile-info',
  api: '#my-api',
  posts: '#my-posts',
  subscriptions: '#my-subscriptions',
  comments: '#my-comments'
}

const scrollToSection = async (key) => {
  activeSection.value = key
  await nextTick()
  const target = document.querySelector(sectionMap[key])
  if (!target) return

  const top = target.getBoundingClientRect().top + window.scrollY - 110
  window.scrollTo({
    top,
    behavior: 'smooth'
  })
}

const handleScroll = () => {
  const entries = Object.entries(sectionMap)
    .map(([key, selector]) => {
      const el = document.querySelector(selector)
      if (!el) return null
      return {
        key,
        distance: Math.abs(el.getBoundingClientRect().top - 120)
      }
    })
    .filter(Boolean)
    .sort((a, b) => a.distance - b.distance)

  if (entries.length) {
    activeSection.value = entries[0].key
  }
}

onMounted(() => {
  loadProfile()
  loadCenterStat()
  loadMyApis()
  loadMyPosts()
  loadMySubscriptions()
  loadMyComments()
  window.addEventListener('scroll', handleScroll, { passive: true })
  nextTick(handleScroll)
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.profile-page {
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

.profile-hero {
  scroll-margin-top: 110px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 22px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.profile-page :deep(.el-button.is-round) {
  padding-inline: 18px;
}

.profile-main {
  display: flex;
  align-items: center;
  gap: 18px;
  min-width: 0;
}

.profile-avatar {
  flex: 0 0 auto;
  border: 4px solid #ffffff;
  box-shadow: 0 12px 26px rgba(31, 41, 55, 0.14);
}

.profile-copy {
  min-width: 0;
}

.profile-eyebrow {
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--brand);
  font-weight: 700;
}

.profile-copy h1 {
  margin: 4px 0 6px;
  font-size: 28px;
  line-height: 1.25;
  color: var(--text-main);
}

.profile-copy p {
  margin: 0;
  max-width: 620px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-sub);
}

.profile-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.profile-tags span,
.item-pill {
  padding: 6px 12px;
  font-size: 13px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
}

.profile-actions {
  display: flex;
  gap: 10px;
  flex: 0 0 auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-top: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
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

.stat-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #ffffff;
  background: linear-gradient(120deg, #2563eb, #1d4ed8);
  border-radius: 14px;
  box-shadow: 0 10px 20px rgba(37, 99, 235, 0.24);
}

.stat-card strong {
  display: block;
  font-size: 22px;
  line-height: 1.2;
  color: var(--text-main);
}

.stat-card span {
  display: block;
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.4;
  color: var(--text-sub);
}

.profile-layout {
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr) 300px;
  gap: 16px;
  margin-top: 16px;
  align-items: start;
}

.profile-sidebar,
.content-card,
.mini-card {
  scroll-margin-top: 110px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 18px;
  backdrop-filter: blur(5px);
}

.profile-sidebar {
  position: sticky;
  top: 96px;
  padding: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 12px;
  margin-bottom: 4px;
  color: #4b5563;
  font-size: 14px;
  line-height: 1.4;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.22s ease;
}

.nav-item:hover {
  color: var(--brand);
  background: #f3f7ff;
}

.nav-item.active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(120deg, #2563eb, #1d4ed8);
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.25);
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.content-card,
.mini-card {
  padding: 18px;
}

.profile-form :deep(.el-input__wrapper),
.profile-form :deep(.el-textarea__inner),
.profile-form :deep(.el-select__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #d9e1ef inset;
}

.profile-form :deep(.el-input__wrapper:hover),
.profile-form :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #c8d4ea inset;
}

.profile-form :deep(.el-textarea__inner:focus),
.profile-form :deep(.el-input__wrapper.is-focus),
.profile-form :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25) inset;
}

.section-heading,
.mini-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.section-heading span,
.mini-heading span {
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.04em;
  color: #7a8699;
}

.section-heading h2,
.mini-heading h2 {
  margin: 2px 0 0;
  font-size: 18px;
  line-height: 1.4;
  color: var(--text-main);
}

.ghost-action,
.detail-action {
  appearance: none;
  padding: 7px 12px;
  color: #334155;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.2;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.ghost-action:hover,
.detail-action:hover {
  color: var(--brand);
  border-color: #bfd0f2;
  background: #f3f7ff;
  transform: translateY(-1px);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.info-item {
  padding: 14px;
  background: #ffffff;
  border: 1px solid #edf2f8;
  border-radius: 14px;
}

.info-item span {
  display: block;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
}

.info-item strong {
  display: block;
  margin-top: 6px;
  font-size: 15px;
  line-height: 1.4;
  color: var(--text-main);
}

.api-list,
.post-list,
.subscription-list,
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.api-item,
.post-item {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding: 16px;
  background: #ffffff;
  border: 1px solid #edf2f8;
  border-radius: 14px;
  transition: transform 0.22s ease, background-color 0.22s ease;
}

.api-item:hover,
.post-item:hover {
  background: #f8fbff;
  transform: translateY(-2px);
}

.item-left {
  min-width: 0;
}

.item-topline {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
}

.item-substatus {
  display: inline-flex;
  align-items: center;
  min-height: 30px;
  font-size: 13px;
  line-height: 1.4;
  color: #64748b;
}

.api-item h3,
.post-item h3 {
  margin: 0;
  font-size: 18px;
  line-height: 1.45;
  color: var(--text-main);
}

.api-item p,
.post-item p {
  margin: 6px 0 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-sub);
}

.item-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 10px;
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.2px;
  color: #7a8699;
}

.detail-action {
  align-self: center;
  flex: 0 0 auto;
}

.item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
  flex: 0 0 auto;
}

.post-date {
  flex: 0 0 auto;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
}

.activity-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.subscription-item,
.comment-item {
  padding: 12px;
  background: #ffffff;
  border: 1px solid #edf2f8;
  border-radius: 14px;
}

.subscription-item {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.subscription-item strong {
  display: block;
  font-size: 14px;
  line-height: 1.45;
  color: var(--text-main);
}

.subscription-item span,
.subscription-item em,
.comment-item span {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.4;
  color: #7a8699;
  font-style: normal;
}

.comment-item p {
  margin: 0;
  font-size: 14px;
  line-height: 1.65;
  color: #374151;
}

.comment-item {
  cursor: pointer;
  transition: transform 0.22s ease, background-color 0.22s ease, border-color 0.22s ease;
}

.comment-item:hover {
  background: #f8fbff;
  border-color: #dbe7f8;
  transform: translateY(-2px);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 1100px) {
  .profile-layout {
    grid-template-columns: 170px minmax(0, 1fr);
  }

  .activity-panel {
    grid-column: 2;
  }
}

@media (max-width: 900px) {
  .profile-hero,
  .profile-main {
    align-items: flex-start;
    flex-direction: column;
  }

  .profile-actions {
    width: 100%;
    flex-wrap: wrap;
  }

  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .profile-layout {
    grid-template-columns: 1fr;
  }

  .profile-sidebar,
  .activity-panel {
    position: static;
    grid-column: auto;
  }

  .profile-sidebar {
    display: flex;
    overflow-x: auto;
    gap: 8px;
    scrollbar-width: none;
  }

  .profile-sidebar::-webkit-scrollbar {
    display: none;
  }

  .nav-item {
    flex: 0 0 auto;
    margin-bottom: 0;
  }
}

@media (max-width: 640px) {
  .profile-page {
    margin-top: 78px;
    padding: 18px 14px;
    border-radius: 18px;
  }

  .profile-hero,
  .content-card,
  .mini-card {
    padding: 16px;
  }

  .profile-copy h1 {
    font-size: 24px;
  }

  .section-heading,
  .mini-heading,
  .dialog-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .ghost-action,
  .detail-action,
  .dialog-footer .el-button {
    width: 100%;
  }

  .stats-grid,
  .info-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .api-item,
  .post-item,
  .subscription-item {
    flex-direction: column;
  }

  .detail-action {
    align-self: flex-start;
  }

  .item-side {
    align-items: flex-start;
  }
}

@media (max-width: 480px) {
  .profile-page {
    margin-top: 74px;
    padding: 12px 10px;
  }

  .profile-avatar {
    width: 68px;
    height: 68px;
  }

  .profile-actions {
    width: 100%;
    flex-direction: column;
  }

  .profile-actions :deep(.el-button) {
    width: 100%;
    margin-left: 0;
  }

  .item-topline {
    flex-wrap: wrap;
  }
}
.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.upload-tip {
  font-size: 12px;
  color: #9ca3af;
}
</style>
