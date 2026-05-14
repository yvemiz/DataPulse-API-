<template>
  <el-drawer
    :model-value="modelValue"
    size="380px"
    direction="rtl"
    class="profile-drawer"
    @close="emit('update:modelValue', false)"
  >
    <template #header>
      <div class="drawer-header">
        <span>用户资料</span>
      </div>
    </template>

    <div v-loading="loading">
      <div class="profile-card">
      <el-avatar :size="72" :src="safeUser.avatar" class="profile-avatar" />
      <div class="profile-main">
        <h3>{{ safeUser.nickname }}</h3>
        <p>{{ safeUser.signature }}</p>
        <div class="profile-tags">
          <span v-for="tag in safeUser.tags" :key="tag">{{ tag }}</span>
        </div>
      </div>
      </div>

      <div class="profile-info">
        <div class="info-grid">
          <div class="stat-item">
            <span>API</span>
            <strong>{{ safeUser.apiCount }}</strong>
          </div>
          <div class="stat-item">
            <span>帖子</span>
            <strong>{{ safeUser.postCount }}</strong>
          </div>
          <div class="stat-item">
            <span>评论</span>
            <strong>{{ safeUser.commentCount }}</strong>
          </div>
        </div>

        <div class="info-item">
          <span>用户 ID</span>
          <strong>{{ safeUser.userId || '暂无' }}</strong>
        </div>
        <div class="info-item">
          <span>账号</span>
          <strong>{{ safeUser.account || '暂未公开' }}</strong>
        </div>
        <div class="info-item">
          <span>学校 / 学院</span>
          <strong>{{ safeUser.college || '暂未填写' }}</strong>
        </div>
        <div class="info-item">
          <span>学历</span>
          <strong>{{ safeUser.education || '暂未填写' }}</strong>
        </div>
        <div class="info-item">
          <span>加入时间</span>
          <strong>{{ safeUser.createTime || '暂无' }}</strong>
        </div>
      </div>

      <div class="drawer-actions">
        <el-button @click="emit('update:modelValue', false)">关闭</el-button>
        <el-button
          v-if="!safeUser.isSelf"
          type="primary"
          :disabled="!safeUser.canChat"
          @click="emit('chat', safeUser)"
        >
          私信
        </el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserHomeDetail } from '@/http/data/userhome'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  user: {
    type: Object,
    default: () => ({})
  },
})

const emit = defineEmits(['update:modelValue', 'chat'])
const loading = ref(false)
const remoteUser = ref({})

const safeUser = computed(() => ({
  userId: remoteUser.value?.userId || props.user?.userId || '',
  account: remoteUser.value?.account || '',
  nickname: remoteUser.value?.nickname || props.user?.nickname || props.user?.name || '社区开发者',
  avatar: remoteUser.value?.avatar || props.user?.avatar || 'https://via.placeholder.com/120x120.png?text=User',
  signature: remoteUser.value?.signature || props.user?.signature || '',
  college: remoteUser.value?.college || '',
  education: remoteUser.value?.education || '',
  createTime: remoteUser.value?.createTime || '',
  apiCount: Number(remoteUser.value?.apiCount) || 0,
  postCount: Number(remoteUser.value?.postCount) || 0,
  commentCount: Number(remoteUser.value?.commentCount) || 0,
  isSelf: !!remoteUser.value?.isSelf,
  canChat: !!remoteUser.value?.canChat,
  chatUserId: remoteUser.value?.chatUserId || props.user?.userId || '',
  tags: Array.isArray(props.user?.tags) && props.user.tags.length
    ? props.user.tags
    : [props.user?.roleLabel || '社区用户', props.user?.fromLabel || '开发者']
}))

const loadUserDetail = async () => {
  if (!props.modelValue || !props.user?.userId) return

  loading.value = true
  try {
    const res = await getUserHomeDetail({ userId: props.user.userId })
    if (res && res.code === 200 && res.data) {
      remoteUser.value = res.data
    } else {
      ElMessage.warning(res?.msg || '获取用户资料失败')
    }
  } catch (error) {
    console.error('获取用户主页失败:', error)
    ElMessage.error(error?.response?.data?.msg || error?.message || '获取用户资料失败')
  } finally {
    loading.value = false
  }
}

watch(
  () => [props.modelValue, props.user?.userId],
  () => {
    remoteUser.value = {}
    loadUserDetail()
  },
  { immediate: true }
)
</script>

<style scoped>
.drawer-header {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.profile-card {
  display: flex;
  gap: 16px;
  padding: 18px;
  border-radius: 20px;
  background: linear-gradient(145deg, #f8fbff, #eef5ff);
  border: 1px solid #dbe7f8;
}

.profile-main {
  min-width: 0;
}

.profile-main h3 {
  margin: 2px 0 8px;
  font-size: 22px;
  line-height: 1.3;
  color: #0f172a;
}

.profile-main p {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: #64748b;
}

.profile-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.profile-tags span {
  display: inline-flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #dbe7f8;
  color: #2563eb;
  font-size: 12px;
  font-weight: 600;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 20px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.stat-item {
  padding: 14px 12px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid #e7eef9;
  text-align: center;
}

.stat-item span {
  display: block;
  font-size: 12px;
  color: #94a3b8;
}

.stat-item strong {
  display: block;
  margin-top: 8px;
  font-size: 18px;
  color: #0f172a;
}

.info-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid #e7eef9;
}

.info-item span {
  display: block;
  font-size: 12px;
  color: #94a3b8;
}

.info-item strong {
  display: block;
  margin-top: 8px;
  font-size: 14px;
  line-height: 1.7;
  color: #1e293b;
  word-break: break-word;
}

.drawer-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 24px;
}
</style>
