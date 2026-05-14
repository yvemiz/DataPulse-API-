<template>
	<view class="chat-page" :class="themeClass">
		<view class="chat-header">
			<view class="user-main">
				<image :src="chatAvatar" class="header-avatar" mode="aspectFill"></image>
				<view class="user-copy">
					<text class="user-title">{{ chatTitle }}</text>
					<text class="user-subtitle">{{ isSystemChat ? '系统消息暂不支持回复' : '消息已同步' }}</text>
				</view>
			</view>
			<view class="more-btn" @tap="showChatActions">
				<uni-icons type="more-filled" size="20" color="#64748b"></uni-icons>
			</view>
		</view>

		<scroll-view class="message-scroll" scroll-y :scroll-into-view="lastMessageAnchor" scroll-with-animation>
			<view v-if="historyLoading" class="message-state">聊天记录加载中...</view>
			<view v-else-if="!messages.length" class="message-state">暂无聊天记录，开始发送第一条消息吧</view>
			<view v-else class="message-list">
				<view v-for="(msg, index) in messages" :key="msg.id || index">
					<view v-if="shouldShowTime(msg, messages[index - 1])" class="time-divider">
						<text>{{ formatDividerTime(msg.time) }}</text>
					</view>
					<view class="message-item" :class="msg.from === 'me' ? 'me' : 'other'">
						<image v-if="msg.from !== 'loading'" :src="msg.from === 'me' ? myAvatar : chatAvatar" class="message-avatar" mode="aspectFill"></image>
						<view class="bubble" @longpress="copyMessage(msg.text)">
							<text v-if="msg.from === 'loading'">AI 正在思考...</text>
							<rich-text v-else-if="msg.from === 'other' && receiverId === 'AGENT'" class="markdown-body" :nodes="msg.html || msg.text"></rich-text>
							<text v-else>{{ msg.text }}</text>
							<view v-if="msg.citations?.length" class="bubble-citations">
								<text v-for="(cit, ci) in msg.citations" :key="ci" class="citation-tag" @tap="goApiDetail(cit)">
									{{ cit.title || cit.name || 'API' }}
								</text>
							</view>
						</view>
					</view>
				</view>
				<view id="last-message-anchor" class="last-anchor"></view>
			</view>
		</scroll-view>

		<view class="composer">
			<textarea
				v-model="draft"
				class="composer-input"
				maxlength="500"
				:disabled="isSystemChat"
				:placeholder="isSystemChat ? '系统消息暂不支持回复' : '输入消息，长按气泡可复制'">
			</textarea>
			<button class="send-btn snowy-btn-primary" size="mini" :loading="sending" :disabled="isSystemChat" @tap="send">发送</button>
		</view>
	</view>
</template>

<script setup>
	import { computed, nextTick, ref } from 'vue'
	import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
	import store from '@/store/index'
	import messageApi from '@/api/biz/message-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const receiverId = ref('')
	const chatTitle = ref('会话')
	const chatAvatar = ref('https://via.placeholder.com/80x80.png?text=User')
	const chatType = ref(2)
	const messages = ref([])
	const draft = ref('')
	const historyLoading = ref(false)
	const sending = ref(false)
	const lastMessageAnchor = ref('')

	const userInfo = computed(() => store.getters.userInfo || {})
	const myAvatar = computed(() => normalizeAvatar(userInfo.value.avatar, 'Me'))
	const isSystemChat = computed(() => {
		if (receiverId.value === 'AGENT') return false
		return receiverId.value === 'SYSTEM_AI' || Number(chatType.value) === 1 || Number(chatType.value) === 3
	})
	const themeClass = computed(() => getThemeClass())

	onLoad((options) => {
		applyThemeChrome()
		receiverId.value = options.receiverId || ''
		chatTitle.value = decodeText(options.title) || '会话'
		chatAvatar.value = normalizeAvatar(decodeText(options.avatar), chatTitle.value)
		chatType.value = Number(options.type || 2)
		uni.setNavigationBarTitle({
			title: chatTitle.value
		})
		fetchChatHistory()
	})

	onPullDownRefresh(async () => {
		await fetchChatHistory()
		uni.stopPullDownRefresh()
	})

	const decodeText = (value) => {
		if (!value) return ''
		try {
			return decodeURIComponent(value)
		} catch (error) {
			return value
		}
	}

	const normalizeAvatar = (avatar, text = 'User') => {
		const value = (avatar || '').replace(/`/g, '').trim()
		return value || `https://via.placeholder.com/80x80.png?text=${encodeURIComponent(text)}`
	}

	const formatDividerTime = (timeStr) => {
		if (!timeStr || timeStr === '刚刚') return timeStr || ''
		const date = new Date(String(timeStr).replace(/-/g, '/'))
		if (Number.isNaN(date.getTime())) return String(timeStr)
		const y = date.getFullYear()
		const m = String(date.getMonth() + 1).padStart(2, '0')
		const d = String(date.getDate()).padStart(2, '0')
		const h = String(date.getHours()).padStart(2, '0')
		const min = String(date.getMinutes()).padStart(2, '0')
		return `${y}/${m}/${d} ${h}:${min}`
	}

	const shouldShowTime = (curr, prev) => {
		if (!prev) return true
		if (!curr?.time || curr.time === '刚刚') return false
		const currDate = new Date(String(curr.time).replace(/-/g, '/'))
		const prevDate = new Date(String(prev.time).replace(/-/g, '/'))
		if (Number.isNaN(currDate.getTime()) || Number.isNaN(prevDate.getTime())) return false
		return currDate - prevDate > 5 * 60 * 1000
	}

	const fetchChatHistory = async () => {
		if (!receiverId.value) return
		historyLoading.value = true
		try {
			if (receiverId.value === 'AGENT') {
				const res = await messageApi.agentHistory()
				const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
				messages.value = rawList.flatMap(item => [
					item.queryText ? {
						id: item.queryId ? 'q-' + item.queryId : Date.now(),
						from: 'me',
						text: item.queryText,
						time: item.createTime || ''
					} : null,
					item.answerText ? {
						id: item.queryId || Date.now() + 1,
						from: 'other',
						text: item.answerText,
						html: markdownToHtml(item.answerText),
						time: item.createTime || '',
						citations: Array.isArray(item.citations) ? item.citations : []
					} : null
				]).filter(Boolean)
			} else {
				const res = await messageApi.chatHistory({ receiver_id: receiverId.value })
				const rawHistory = Array.isArray(res) ? res : (res?.records || res?.data || [])
				messages.value = rawHistory.map(item => ({
					id: item.messageId,
					from: item.senderId === receiverId.value || (!item.senderId && receiverId.value === 'SYSTEM_AI') ? 'other' : 'me',
					text: item.content || '',
					time: item.createTime || ''
				}))
			}
			scrollToBottom()
		} catch (error) {
			console.error('获取聊天历史失败:', error)
			uni.$snowy.modal.msg('聊天记录加载失败')
		} finally {
			historyLoading.value = false
		}
	}

	const scrollToBottom = async () => {
		await nextTick()
		lastMessageAnchor.value = ''
		await nextTick()
		lastMessageAnchor.value = 'last-message-anchor'
	}

	const send = async () => {
		const text = draft.value.trim()
		if (!text) {
			uni.$snowy.modal.msg('请输入消息内容')
			return
		}
		if (!receiverId.value || isSystemChat.value || sending.value) return

		sending.value = true
		try {
			if (receiverId.value === 'AGENT') {
				messages.value.push({
					id: Date.now(),
					from: 'me',
					text,
					time: '刚刚'
				})
				draft.value = ''
				scrollToBottom()
				const loadingId = 'loading-' + Date.now()
				messages.value.push({
					id: loadingId,
					from: 'loading',
					text: 'AI 正在思考...',
					time: '刚刚'
				})
				scrollToBottom()

				const res = await messageApi.agentQuery({ query: text })
				const answer = res?.answerText || res?.data?.answerText || res?.content || JSON.stringify(res)

				messages.value = messages.value.filter(m => m.id !== loadingId)
				messages.value.push({
					id: Date.now() + 1,
					from: 'other',
					text: answer,
					html: markdownToHtml(answer),
					time: '刚刚',
					citations: Array.isArray(res?.citations || res?.data?.citations) ? (res.citations || res.data.citations) : []
				})
				scrollToBottom()
			} else {
				await messageApi.sendMessage({
					receiver_id: receiverId.value,
					message_type: 2,
					content: text
				})
				messages.value.push({
					id: Date.now(),
					from: 'me',
					text,
					time: '刚刚'
				})
				draft.value = ''
				scrollToBottom()
			}
		} catch (error) {
			console.error('发送消息失败:', error)
			messages.value = messages.value.filter(m => !m.id.startsWith('loading-'))
			uni.$snowy.modal.msg('发送失败，请稍后重试')
		} finally {
			sending.value = false
		}
	}

	const markdownToHtml = (md) => {
		if (!md) return ''
		let html = md
			.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
			.replace(/```(\\w*)\n?([\\s\\S]*?)```/g, '<pre style="background:#1e293b;color:#e2e8f0;padding:16rpx;border-radius:16rpx;font-size:22rpx;overflow-x:auto;white-space:pre-wrap;margin:12rpx 0;">$2</pre>')
			.replace(/`([^`]+)`/g, '<code style="background:#f1f5f9;color:#dc2626;padding:2rpx 8rpx;border-radius:6rpx;font-size:24rpx;">$1</code>')
			.replace(/\\*\\*([^*]+)\\*\\*/g, '<strong>$1</strong>')
			.replace(/\\*([^*]+)\\*/g, '<em>$1</em>')
			.replace(/^### (.+)$/gm, '<h3 style="font-size:30rpx;font-weight:700;margin:16rpx 0 8rpx;">$1</h3>')
			.replace(/^## (.+)$/gm, '<h2 style="font-size:34rpx;font-weight:700;margin:20rpx 0 10rpx;">$1</h2>')
			.replace(/^# (.+)$/gm, '<h1 style="font-size:38rpx;font-weight:700;margin:24rpx 0 12rpx;">$1</h1>')
			.replace(/^- (.+)$/gm, '<li style="margin:4rpx 0;font-size:26rpx;">$1</li>')
			.replace(/\n{2,}/g, '<br>')
		return html
	}

	const goApiDetail = (citation) => {
		const id = citation?.apiId || citation?.id || ''
		if (id) {
			uni.navigateTo({ url: `/pages/market/detail?id=${encodeURIComponent(id)}` })
		}
	}

	const copyMessage = (text) => {
		if (!text) return
		uni.setClipboardData({
			data: text,
			success: () => uni.$snowy.modal.msg('消息已复制')
		})
	}

	const showChatActions = () => {
		uni.showActionSheet({
			itemList: ['刷新聊天记录', '复制最近一条消息'],
			success: (res) => {
				if (res.tapIndex === 0) {
					fetchChatHistory()
					return
				}
				if (res.tapIndex === 1) {
					const last = messages.value[messages.value.length - 1]
					copyMessage(last?.text || '')
				}
			}
		})
	}
</script>

<style lang="scss" scoped>
	.chat-page {
		min-height: 100vh;
		padding: 20rpx 20rpx calc(132rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background:
			radial-gradient(circle at 88% 0%, rgba(96, 165, 250, 0.22), transparent 34%),
			linear-gradient(180deg, #eef6ff 0%, #f3f6fb 42%, #ffffff 100%);
	}

	.chat-header {
		position: sticky;
		top: 0;
		z-index: 10;
		margin-bottom: 18rpx;
		padding: 20rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 18rpx;
		border-radius: 30rpx;
		background: rgba(255, 255, 255, 0.96);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 14rpx 34rpx rgba(15, 23, 42, 0.08);
	}

	.user-main {
		flex: 1;
		min-width: 0;
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.header-avatar,
	.message-avatar {
		background: #dbeafe;
		flex-shrink: 0;
	}

	.header-avatar {
		width: 76rpx;
		height: 76rpx;
		border-radius: 24rpx;
	}

	.user-copy {
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.user-title {
		font-size: 30rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.user-subtitle {
		font-size: 22rpx;
		color: #94a3b8;
	}

	.more-btn {
		width: 62rpx;
		height: 62rpx;
		border-radius: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #f8fafc;
	}

	.message-scroll {
		height: calc(100vh - 252rpx - env(safe-area-inset-bottom));
		border-radius: 34rpx;
		background: rgba(248, 250, 252, 0.88);
		border: 1rpx solid rgba(226, 232, 240, 0.88);
	}

	.message-state {
		padding: 88rpx 24rpx;
		text-align: center;
		color: #94a3b8;
		font-size: 26rpx;
	}

	.message-list {
		padding: 24rpx;
	}

	.time-divider {
		display: flex;
		justify-content: center;
		margin: 22rpx 0;
	}

	.time-divider text {
		padding: 6rpx 18rpx;
		border-radius: 999rpx;
		background: #e2e8f0;
		color: #64748b;
		font-size: 22rpx;
	}

	.message-item {
		display: flex;
		align-items: flex-start;
		gap: 14rpx;
		margin-bottom: 24rpx;
	}

	.message-item.me {
		flex-direction: row-reverse;
	}

	.message-avatar {
		width: 64rpx;
		height: 64rpx;
		border-radius: 22rpx;
	}

	.bubble {
		max-width: 72%;
		padding: 18rpx 22rpx;
		border-radius: 24rpx;
		background: #ffffff;
		box-shadow: 0 8rpx 22rpx rgba(15, 23, 42, 0.06);
		color: #0f172a;
		font-size: 27rpx;
		line-height: 1.65;
		word-break: break-word;
	}

	.me .bubble {
		background: #dbeafe;
		color: #1e3a8a;
	}

	.composer {
		position: fixed;
		left: 20rpx;
		right: 20rpx;
		bottom: calc(20rpx + env(safe-area-inset-bottom));
		display: flex;
		align-items: flex-end;
		gap: 16rpx;
		padding: 18rpx;
		border-radius: 32rpx;
		background: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 18rpx 42rpx rgba(15, 23, 42, 0.12);
	}

	.composer-input {
		flex: 1;
		height: 64rpx;
		padding: 0 20rpx;
		border-radius: 24rpx;
		background: #f8fafc;
		color: #0f172a;
		font-size: 27rpx;
		line-height: 64rpx;
	}

	.send-btn {
		width: 128rpx;
		height: 64rpx;
		border-radius: 999rpx;
	}

	.last-anchor {
		height: 1rpx;
	}

	.bubble-citations {
		display: flex;
		flex-wrap: wrap;
		gap: 8rpx;
		margin-top: 14rpx;
		padding-top: 14rpx;
		border-top: 1rpx solid rgba(226, 232, 240, 0.6);
	}

	.citation-tag {
		padding: 6rpx 16rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 700;
		color: #ffffff;
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
	}
</style>
