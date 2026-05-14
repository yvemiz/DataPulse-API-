<template>
  <div class="message-page" :class="mobileClass">
    <div class="message-left">
      <div class="left-header">
        <el-input v-model="search" placeholder="搜索"  :prefix-icon="Search" clearable class="search-input" />
      </div>
      <div class="chat-list">
        <div class="chat-item" v-for="c in filteredChats" :key="c.id" @click="openChat(c.id)" :class="{ active: c.id === selectedId }">
          <div class="chat-avatar">
            <el-avatar :size="40" :src="c.avatar" />
          </div>
          <div class="chat-main">
            <div class="chat-top">
              <div class="chat-title">
                <span class="title-text">{{ c.title }}</span>
                <el-tag v-if="c.type === 1" size="small" type="success" effect="plain" class="type-tag">AI</el-tag>
                <el-tag v-if="c.type === 3" size="small" type="warning" effect="plain" class="type-tag">系统</el-tag>
                <el-badge v-if="c.unread > 0" :value="c.unread > 99 ? '99+' : c.unread" class="unread-badge" />
              </div>
              <div class="chat-time">{{ c.time }}</div>
            </div>
            <div class="chat-sub">{{ c.subtitle }}</div>
          </div>
        </div>
      </div>
    </div>
    <div class="message-right">
      <div v-if="selectedChat" class="chat-panel">
        <div class="chat-header">
          <div class="chat-header-title">{{ selectedChat.title }}</div>
        </div>
        <div class="chat-content" ref="chatContentRef">
          <div v-for="(m, index) in selectedMessages" :key="m.id">
            <!-- 时间分隔符（简单演示：如果是第一条或者与上一条时间间隔较大，这里简化为每条都可能带时间，或只在顶部显示一个） -->
            <div v-if="index === 0 || shouldShowTime(m, selectedMessages[index-1])" class="time-divider">
              <span>{{ formatDividerTime(m.time) }}</span>
            </div>
            
            <div :class="['message-item', m.from === 'me' ? 'me' : 'other']">
              <el-avatar :size="36" :src="m.from === 'me' ? 'https://via.placeholder.com/80x80.png?text=Me' : selectedChat.avatar" class="message-avatar" />
              <div class="bubble">
                <div class="bubble-text" v-if="m.isLoading">
                  <span class="typing-indicator">正在思考</span>
                  <span class="typing-dots"><span>.</span><span>.</span><span>.</span></span>
                </div>
                <div class="bubble-text" v-else-if="m.from === 'other' && selectedId === 'AGENT'" v-html="renderMarkdown(m.text)"></div>
                <div class="bubble-text" v-else>{{ m.text }}</div>
                <div v-if="m.citations && m.citations.length" class="citations">
                  <el-tag v-for="cite in m.citations" :key="cite.title || cite" size="small"
                    :effect="cite.id ? 'plain' : 'plain'"
                    :type="cite.id ? 'primary' : 'info'"
                    class="cite-tag"
                    :class="{ 'cite-clickable': cite.id }"
                    @click="goToApiDetail(cite)">
                    {{ cite.title || cite }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="composer">
          <el-input v-model="draft" placeholder="请输入消息" type="textarea" :rows="3" />
          <el-button type="primary" class="send-btn" @click="send">发送</el-button>
        </div>
      </div>
      <div v-else class="placeholder">
        <el-icon class="placeholder-icon" size="84">
          <Message />
        </el-icon>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Message } from '@element-plus/icons-vue'
import { messageList, chatHistory, sendMessage, agentQuery, agentHistory } from '@/http/data/message'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { ensureCurrentUserId } from '@/utils/currentUser'
import { marked } from 'marked'

// 配置marked选项
marked.setOptions({
  breaks: true,
  gfm: true,
})

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()

const AGENT_AVATAR = 'data:image/svg+xml,' + encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 80 80"><rect width="80" height="80" rx="16" fill="#409eff"/><text x="40" y="48" text-anchor="middle" font-size="28" fill="white" font-family="Arial">AI</text></svg>')
const search = ref('')
const chats = ref([])

const getMessageList = async () => {
  try {
    const res = await messageList()
    if (res && res.code === 200) {
      const rawList = res.data || []
      chats.value = rawList.map(item => {
        // 将旧的SYSTEM_AI合并到新的AGENT，避免用户误发消息到旧入口
        if (item.chat_id === 'SYSTEM_AI') return null
        return {
          id: item.chat_id,
          title: item.chat_name,
          subtitle: item.lastMessage,
          time: formatTime(item.lastTime),
          unread: item.not_read_count || 0,
          avatar: item.chat_avatar || getDefaultAvatar(item.chat_id),
          type: item.message_type
        }
      }).filter(Boolean)
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr.replace(/-/g, '/'))
  const now = new Date()
  
  if (date.toDateString() === now.toDateString()) {
    return timeStr.split(' ')[1].substring(0, 5) // HH:mm
  }
  return timeStr.substring(5, 10).replace('-', '/') // MM/DD
}

// 格式化对话中的中间时间显示
const formatDividerTime = (timeStr) => {
  if (!timeStr || timeStr === '刚刚') return timeStr
  // 简单处理：如果是 2026-04-08 10:00:00，显示 2026/01/17 18:20
  const date = new Date(timeStr.replace(/-/g, '/'))
  if (isNaN(date)) return timeStr
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}/${m}/${d} ${h}:${min}`
}

const shouldShowTime = (curr, prev) => {
  if (!prev) return true
  if (curr.time === '刚刚') return false
  // 如果间隔超过 5 分钟则显示时间
  const currDate = new Date(curr.time.replace(/-/g, '/'))
  const prevDate = new Date(prev.time.replace(/-/g, '/'))
  if (isNaN(currDate) || isNaN(prevDate)) return false
  return (currDate - prevDate) > 5 * 60 * 1000
}

// 将Markdown文本渲染为HTML（用于AI回答）
const renderMarkdown = (text) => {
  if (!text) return ''
  try {
    return marked.parse(text)
  } catch {
    return text
  }
}

// 点击引用标签跳转到API详情页
const goToApiDetail = (cite) => {
  if (cite.id) {
    router.push(`/Producation/${cite.id}`)
  }
}

const chatContentRef = ref(null)

// 滚动聊天内容到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContentRef.value) {
      chatContentRef.value.scrollTop = chatContentRef.value.scrollHeight
    }
  })
}

const getDefaultAvatar = (id) => {
  if (id === 'SYSTEM_AI') {
    return 'https://via.placeholder.com/80x80.png?text=AI'
  }
  return 'https://via.placeholder.com/80x80.png?text=User'
}

const filteredChats = computed(() => {
  const q = search.value.trim()
  if (!q) return chats.value
  return chats.value.filter(c => c.title.includes(q) || c.subtitle.includes(q))
})

const selectedId = ref(null)
const draft = ref('')
const messagesMap = ref({})

const ensureAgentChat = () => {
  const exists = chats.value.find(c => c.id === 'AGENT')
  if (!exists) {
    chats.value.unshift({
      id: 'AGENT',
      title: 'AI 助手',
      subtitle: '向我提问API相关问题',
      time: '',
      unread: 0,
      avatar: AGENT_AVATAR,
      type: 1
    })
  }
}

const syncCurrentUserId = async () => {
  await ensureCurrentUserId(userStore)
}

const ensureRouteChat = () => {
  const chatId = route.query.chatId
  if (!chatId) return
  syncCurrentUserId().then(() => {
    if (String(chatId) === String(userStore.userId)) {
      ElMessage.warning('不能给自己发消息')
      return
    }

    const existing = chats.value.find((item) => String(item.id) === String(chatId))
    if (!existing) {
      chats.value.unshift({
        id: String(chatId),
        title: route.query.chatName || '新的会话',
        subtitle: route.query.chatSubtitle || '点击开始发送第一条消息',
        time: '',
        unread: 0,
        avatar: route.query.chatAvatar || 'https://via.placeholder.com/80x80.png?text=User',
        type: 2
      })
    }

    openChat(String(chatId))
  })
}

const fetchChatHistory = async (receiverId) => {
  // AI Agent使用独立的历史记录接口
  if (receiverId === 'AGENT') {
    try {
      const res = await agentHistory()
      if (res && res.code === 200) {
        const logs = res.data || []
        const msgs = []
        logs.forEach(log => {
          // 用户问题
          msgs.push({
            id: log.queryId + '_q',
            from: 'me',
            text: log.queryText,
            time: log.createTime
          })
          // AI回答
          msgs.push({
            id: log.queryId + '_a',
            from: 'other',
            text: log.answerText || '',
            time: log.createTime,
            citations: (log.citations || []).map(c => ({ title: c.title, id: c.id }))
          })
        })
        messagesMap.value['AGENT'] = msgs
        scrollToBottom()
      }
    } catch (error) {
      console.error('获取AI历史记录失败:', error)
    }
    return
  }

  try {
    const res = await chatHistory({ receiver_id: receiverId })
    if (res && res.code === 200) {
      const rawHistory = res.data || []
      messagesMap.value[receiverId] = rawHistory.map(item => ({
        id: item.messageId,
        // 如果发送者是当前会话的对象，则是 other，否则是 me
        from: item.senderId === receiverId ? 'other' : 'me',
        text: item.content,
        time: item.createTime
      }))
      scrollToBottom()
    }
  } catch (error) {
    console.error('获取聊天历史失败:', error)
  }
}

const selectedChat = computed(() => chats.value.find(c => c.id === selectedId.value) || null)
const selectedMessages = computed(() => messagesMap.value[selectedId.value] || [])

const openChat = (id) => {
  selectedId.value = id
  if (!messagesMap.value[id]) {
    fetchChatHistory(id)
  }
}

const send = async () => {
  const text = draft.value.trim()
  if (!text || !selectedId.value) return

  // AI Agent 查询
  if (selectedId.value === 'AGENT') {
    const list = messagesMap.value['AGENT'] || (messagesMap.value['AGENT'] = [])
    // 添加用户消息
    list.push({ id: Date.now(), from: 'me', text, time: '刚刚' })
    scrollToBottom()
    draft.value = ''

    // 显示"正在思考..."占位
    const typingId = Date.now() + 1
    list.push({ id: typingId, from: 'other', text: '正在思考...', time: '刚刚', isLoading: true })

    try {
      const res = await agentQuery({ query: text })
      // 移除占位
      const idx = list.findIndex(m => m.id === typingId)
      if (idx !== -1) list.splice(idx, 1)

      if (res && res.code === 200) {
        list.push({
          id: Date.now() + 2,
          from: 'other',
          text: res.data.answer,
          time: '刚刚',
          citations: res.data.citations || []
        })
      } else {
        list.push({ id: Date.now() + 2, from: 'other', text: '抱歉，查询失败，请稍后再试', time: '刚刚' })
      }
    } catch (error) {
      const idx = list.findIndex(m => m.id === typingId)
      if (idx !== -1) list.splice(idx, 1)
      list.push({ id: Date.now() + 2, from: 'other', text: 'AI服务暂时不可用，请稍后再试', time: '刚刚' })
    }

    // 更新左侧列表
    const chat = chats.value.find(c => c.id === 'AGENT')
    if (chat) {
      chat.subtitle = text
      chat.time = '刚刚'
    }
    scrollToBottom()
    return
  }

  // 普通用户聊天
  try {
    const res = await sendMessage({
      receiver_id: selectedId.value,
      message_type: 2,
      content: text
    })

    if (res && res.code === 200) {
      const list = messagesMap.value[selectedId.value] || (messagesMap.value[selectedId.value] = [])
      list.push({
        id: Date.now(),
        from: 'me',
        text,
        time: '刚刚'
      })
      draft.value = ''

      // 更新左侧列表预览
      const chat = chats.value.find(c => c.id === selectedId.value)
      if (chat) {
        chat.subtitle = text
        chat.time = '刚刚'
      }
      scrollToBottom()
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
  }
}

const width = ref(typeof window !== 'undefined' ? window.innerWidth : 1200)
const isMobile = computed(() => width.value <= 992)
const mobileClass = computed(() => {
  if (!isMobile.value) return ''
  return selectedId.value ? 'mobile-chat' : 'mobile-list'
})

const onResize = () => { width.value = window.innerWidth }
onMounted(() => {
  window.addEventListener('resize', onResize)
  getMessageList().then(() => ensureAgentChat())
  ensureRouteChat()
})
onUnmounted(() => { window.removeEventListener('resize', onResize) })

watch(
  () => [route.query.chatId, chats.value.length],
  () => {
    ensureRouteChat()
  },
  { immediate: true }
)
</script>

<style scoped>
.message-page {
  background-color: #203c67;
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 0;
  max-width: 1200px;
  margin: 90px auto 0;
  min-height: calc(100dvh - 90px);
  background: transparent;
  border: 1px solid #0d141e;
  border-radius: 20px;
  overflow: hidden;
}

.message-left {
  background: #ffffff;
  border-right: 1px solid #f0f2f5;
  display: flex;
  flex-direction: column;
  height: calc(100dvh - 90px);
  border-top-left-radius: 20px;
  border-bottom-left-radius: 20px;
}

.left-header {
  padding: 10px 12px;
}

.left-header :deep(.search-input .el-input__wrapper) {
  height: 30px;
  border-radius: 20px;
}

.chat-list {
  overflow-y: auto;
  flex: 1;
  padding: 6px 8px 0;
}

.chat-item {
  display: flex;
  gap: 10px;
  padding: 10px 12px;
  border-bottom: 1px solid #f5f6f8;
  cursor: pointer;
  border-radius: 12px;
}

.chat-main {
  flex: 1;
  min-width: 0;
}

.chat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  max-width: 140px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-tag {
  height: 18px;
  line-height: 16px;
  padding: 0 4px;
  font-size: 10px;
  transform: scale(0.9);
}

.chat-time {
  font-size: 12px;
  color: #909399;
}

.chat-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.message-right {
  display: flex;
  flex-direction: column;
  position: relative;
  min-height: calc(100dvh - 90px);
  background-color: #f7f7f8;
  border-top-right-radius: 20px;
  border-bottom-right-radius: 20px;
}

.placeholder {
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: #f7f7f8;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  color: #d0d2d6;
}

.chat-panel {
  display: flex;
  flex-direction: column;
  height: calc(100dvh - 90px);
}

.chat-header {
  height: 54px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  border-bottom: 1px solid #f0f2f5;
  background: #ffffff;
}

.chat-header-title {
  font-size: 16px;
  font-weight: 600;
}

.chat-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f3f4f6; /* 聊天区域浅灰色背景 */
}

.time-divider {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.time-divider span {
  font-size: 12px;
  color: #9ca3af;
  background: #e5e7eb;
  padding: 2px 10px;
  border-radius: 10px;
}

.message-item {
  display: flex;
  margin-bottom: 24px;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.message-item.me {
  flex-direction: row-reverse;
  justify-content: flex-start;
}

.message-item.other {
  flex-direction: row;
  justify-content: flex-start;
}

.bubble {
  max-width: 65%;
  padding: 12px 16px;
  border-radius: 12px;
  position: relative;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.me .bubble {
  background-color: #95ec69; /* 微信风格的绿色 */
  color: #000000;
  margin-right: 4px;
  border-top-right-radius: 2px;
}

.other .bubble {
  background-color: #ffffff;
  color: #111827;
  margin-left: 4px;
  border-top-left-radius: 2px;
}

.bubble-text {
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

.message-avatar {
  flex-shrink: 0;
}

.composer {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  border-top: 1px solid #f0f2f5;
  background: #ffffff;
}

.send-btn {
  align-self: flex-end;
}

.chat-item.active {
  background: #f7f7f8;
  border-radius: 12px;
}

.chat-item:hover {
  background: #f9fafb;
}

:deep(.el-textarea__inner) {
  border-radius: 12px;
}

@media (max-width: 992px) {
  .message-page {
    grid-template-columns: 1fr;
    margin: 82px 16px 0;
  }
  .message-page.mobile-list .message-right {
    display: none;
  }
  .message-page.mobile-chat .message-left {
    display: none;
  }
  .message-page.mobile-chat .message-right {
    display: flex;
  }
  .composer {
    position: sticky;
    bottom: 0;
    background: #ffffff;
    border-top: 1px solid #f0f2f5;
  }
  .chat-content {
    padding-bottom: 76px;
  }

  .message-left,
  .message-right,
  .chat-panel {
    height: calc(100dvh - 82px);
    min-height: calc(100dvh - 82px);
  }
}

@media (max-width: 768px) {
  .message-page {
    margin: 78px 12px 0;
    border-radius: 18px;
  }

  .message-left,
  .message-right {
    border-radius: 18px;
  }

  .title-text { font-size: 14px; }
  .chat-time { display: none; }
  .bubble { max-width: 85%; }

  .chat-content {
    padding: 16px;
  }

  .composer {
    flex-direction: column;
  }

  .send-btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .message-page {
    margin: 74px 8px 0;
  }

  .left-header { padding: 8px 10px; }
  .left-header :deep(.search-input .el-input__wrapper) { height: 42px; }
  .composer { padding: 10px 12px; }

  .placeholder {
    width: 180px;
    height: 180px;
  }
}

.citations {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.cite-tag {
  font-size: 11px;
  max-width: 140px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cite-clickable {
  cursor: pointer;
  transition: opacity 0.2s;
}
.cite-clickable:hover {
  opacity: 0.7;
}

/* Markdown渲染样式 */
.bubble-text :deep(p) {
  margin: 0 0 8px;
  line-height: 1.6;
}
.bubble-text :deep(p:last-child) {
  margin-bottom: 0;
}
.bubble-text :deep(strong) {
  font-weight: 600;
}
.bubble-text :deep(code) {
  background: rgba(0,0,0,0.06);
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 13px;
}
.bubble-text :deep(pre) {
  background: rgba(0,0,0,0.06);
  padding: 10px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 8px 0;
}
.bubble-text :deep(pre code) {
  background: none;
  padding: 0;
}
.bubble-text :deep(ul),
.bubble-text :deep(ol) {
  padding-left: 20px;
  margin: 4px 0;
}
.bubble-text :deep(li) {
  margin: 2px 0;
  line-height: 1.5;
}
.bubble-text :deep(a) {
  color: #409eff;
  text-decoration: none;
}
.bubble-text :deep(a:hover) {
  text-decoration: underline;
}
.bubble-text :deep(h1),
.bubble-text :deep(h2),
.bubble-text :deep(h3),
.bubble-text :deep(h4) {
  font-size: inherit;
  font-weight: 600;
  margin: 10px 0 6px;
}
.bubble-text :deep(hr) {
  border: none;
  border-top: 1px solid rgba(0,0,0,0.08);
  margin: 12px 0;
}

.typing-indicator {
  font-size: 14px;
  color: #666;
}

.typing-dots span {
  animation: blink 1.4s infinite both;
  font-size: 18px;
  line-height: 1;
  color: #666;
}

.typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0% { opacity: 0.2; }
  20% { opacity: 1; }
  100% { opacity: 0.2; }
}
</style>
