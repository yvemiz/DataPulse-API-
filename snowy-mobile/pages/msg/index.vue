<template>
	<view class="msg-page" :class="themeClass">
		<view class="search-card">
			<uni-search-bar
				v-model="searchKeyword"
				placeholder="搜索会话或消息"
				@confirm="noop"
				@clear="searchKeyword = ''">
			</uni-search-bar>
		</view>

		<view v-if="chatLoading" class="state-card">会话加载中...</view>
		<view v-else-if="chatError" class="state-card error">
			<text>{{ chatError }}</text>
			<button class="mini-btn snowy-btn-primary" size="mini" @tap="loadChats">重试</button>
		</view>
		<view v-else-if="!filteredChats.length" class="state-card">
			<uni-icons type="chat" size="36" color="#94a3b8"></uni-icons>
			<text>{{ searchKeyword ? '没有匹配的会话' : '暂无消息会话' }}</text>
		</view>

		<view v-else class="chat-list">
			<view
				v-for="item in filteredChats"
				:key="item.id"
				class="chat-item"
				@tap="openChat(item)">
				<image :src="item.avatar" class="chat-avatar" mode="aspectFill"></image>
				<view class="chat-content">
					<view class="chat-top">
						<view class="chat-title-row">
							<text class="chat-title snowy-text-ellipsis">{{ item.title }}</text>
							<text v-if="item.type === 1" class="type-tag ai">AI</text>
							<text v-if="item.type === 3" class="type-tag system">系统</text>
						</view>
						<text class="chat-time">{{ item.time }}</text>
					</view>
					<view class="chat-bottom">
						<text class="chat-subtitle snowy-text-ellipsis">{{ item.subtitle || '暂无消息内容' }}</text>
						<uni-badge v-if="item.unread > 0" :text="item.unread > 99 ? '99+' : item.unread" type="error" size="small"></uni-badge>
					</view>
				</view>
				<uni-icons type="right" size="16" color="#cbd5e1"></uni-icons>
			</view>
		</view>

			<publish-btn />
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
	import messageApi from '@/api/biz/message-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'
import PublishBtn from '@/components/publish-btn/publish-btn.vue'

	const searchKeyword = ref('')
	const chats = ref([])
	const chatLoading = ref(false)
	const chatError = ref('')
	const themeClass = computed(() => getThemeClass())

	const filteredChats = computed(() => {
		const keyword = searchKeyword.value.trim()
		if (!keyword) return chats.value
		return chats.value.filter(item => {
			return (item.title || '').includes(keyword) || (item.subtitle || '').includes(keyword)
		})
	})

	const AGENT_AVATAR = 'https://via.placeholder.com/80x80.png?text=AI'

	const ensureAgentChat = () => {
		const exists = chats.value.find(c => c.id === 'AGENT')
		if (!exists) {
			chats.value.unshift({
				id: 'AGENT',
				title: 'AI 助手',
				subtitle: '向我提问 API 相关问题',
				time: '',
				rawTime: '',
				unread: 0,
				avatar: AGENT_AVATAR,
				type: 1
			})
		}
	}

	const noop = () => {}

	const normalizeAvatar = (avatar, text = 'User') => {
		const value = (avatar || '').replace(/`/g, '').trim()
		return value || `https://via.placeholder.com/80x80.png?text=${encodeURIComponent(text)}`
	}

	const formatTime = (timeStr) => {
		if (!timeStr) return ''
		if (timeStr === '刚刚') return timeStr
		const date = new Date(String(timeStr).replace(/-/g, '/'))
		const now = new Date()
		if (Number.isNaN(date.getTime())) return String(timeStr)
		if (date.toDateString() === now.toDateString()) {
			return String(timeStr).split(' ')[1]?.substring(0, 5) || ''
		}
		return String(timeStr).substring(5, 10).replace('-', '/')
	}

	const loadChats = async () => {
		chatLoading.value = true
		chatError.value = ''
		try {
			const res = await messageApi.messageList()
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			chats.value = rawList.map(item => ({
				id: item.chat_id,
				title: item.chat_name || '未知用户',
				subtitle: item.lastMessage || '',
				time: formatTime(item.lastTime),
				rawTime: item.lastTime || '',
				unread: item.not_read_count || 0,
				avatar: normalizeAvatar(item.chat_avatar, item.chat_id === 'SYSTEM_AI' ? 'AI' : 'User'),
				type: item.message_type
			}))
			ensureAgentChat()
		} catch (error) {
			console.error('获取消息列表失败:', error)
			chatError.value = '消息列表加载失败，请稍后重试'
		} finally {
			chatLoading.value = false
		}
	}

	const openChat = (chat) => {
		const params = [
			`receiverId=${encodeURIComponent(chat.id || '')}`,
			`title=${encodeURIComponent(chat.title || '会话')}`,
			`avatar=${encodeURIComponent(chat.avatar || '')}`,
			`type=${encodeURIComponent(chat.type || 2)}`
		].join('&')
		uni.navigateTo({
			url: `/pages/msg/detail?${params}`
		})
	}

	onPullDownRefresh(async () => {
		await loadChats()
		uni.stopPullDownRefresh()
	})

	onShow(() => {
		applyThemeChrome()
		loadChats()
	})
</script>

<style lang="scss" scoped>
	.msg-page {
		min-height: 100vh;
		padding: 24rpx 24rpx 140rpx;
		box-sizing: border-box;
		background:
			radial-gradient(circle at 90% 0%, rgba(96, 165, 250, 0.22), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 46%, #ffffff 100%);
	}

	.search-card {
		margin-bottom: 20rpx;
		border-radius: 30rpx;
		overflow: hidden;
		background: #ffffff;
		box-shadow: 0 14rpx 32rpx rgba(15, 23, 42, 0.06);
	}

	.state-card {
		min-height: 360rpx;
		border-radius: 34rpx;
		padding: 42rpx 24rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 18rpx;
		text-align: center;
		color: #94a3b8;
		font-size: 26rpx;
		background: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.state-card.error {
		color: #ef4444;
	}

	.mini-btn {
		margin: 0;
	}

	.chat-list {
		display: flex;
		flex-direction: column;
		gap: 18rpx;
	}

	.chat-item {
		display: flex;
		align-items: center;
		gap: 22rpx;
		padding: 24rpx;
		border-radius: 32rpx;
		background: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.chat-avatar {
		width: 100rpx;
		height: 100rpx;
		border-radius: 30rpx;
		flex-shrink: 0;
		background: #dbeafe;
	}

	.chat-content {
		flex: 1;
		min-width: 0;
	}

	.chat-top,
	.chat-bottom,
	.chat-title-row {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.chat-top {
		justify-content: space-between;
		gap: 12rpx;
		margin-bottom: 12rpx;
	}

	.chat-title-row {
		flex: 1;
		gap: 10rpx;
	}

	.chat-title {
		font-size: 30rpx;
		font-weight: 900;
		color: #111827;
	}

	.type-tag {
		padding: 4rpx 10rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		font-weight: 800;
		flex-shrink: 0;
	}

	.type-tag.ai {
		color: #0f766e;
		background: #ccfbf1;
	}

	.type-tag.system {
		color: #b45309;
		background: #fef3c7;
	}

	.chat-time {
		font-size: 24rpx;
		color: #9ca3af;
		flex-shrink: 0;
	}

	.chat-bottom {
		justify-content: space-between;
	}

	.chat-subtitle {
		flex: 1;
		margin-right: 20rpx;
		font-size: 26rpx;
		color: #64748b;
	}
</style>
