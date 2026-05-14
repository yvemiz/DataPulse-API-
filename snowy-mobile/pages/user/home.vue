<template>
	<view class="user-home" :class="themeClass">
		<view v-if="loading" class="state-card">用户资料加载中...</view>
		<view v-else-if="errorText" class="state-card error">
			<text>{{ errorText }}</text>
			<button class="retry-btn snowy-btn-primary" size="mini" @tap="loadUser">重试</button>
		</view>
		<view v-else class="profile-wrap">
			<view class="hero-card">
				<image :src="safeUser.avatar" class="avatar" mode="aspectFill"></image>
				<view class="hero-main">
					<text class="nickname">{{ safeUser.nickname }}</text>
					<text class="signature">{{ safeUser.signature || '这个用户还没有填写签名' }}</text>
				</view>
				<button v-if="!safeUser.isSelf && safeUser.canChat" class="chat-btn" size="mini" @tap="goChat">私信</button>
			</view>

			<view class="stat-grid">
				<view class="stat-item">
					<text class="stat-num">{{ safeUser.apiCount }}</text>
					<text class="stat-label">API</text>
				</view>
				<view class="stat-item">
					<text class="stat-num">{{ safeUser.postCount }}</text>
					<text class="stat-label">帖子</text>
				</view>
				<view class="stat-item">
					<text class="stat-num">{{ safeUser.commentCount }}</text>
					<text class="stat-label">评论</text>
				</view>
			</view>

			<view class="info-card">
				<view class="info-row">
					<text class="label">账号</text>
					<text class="value">{{ safeUser.account || '暂未公开' }}</text>
				</view>
				<view class="info-row">
					<text class="label">学校 / 学院</text>
					<text class="value">{{ safeUser.college || '暂未填写' }}</text>
				</view>
				<view class="info-row">
					<text class="label">学历</text>
					<text class="value">{{ safeUser.education || '暂未填写' }}</text>
				</view>
				<view class="info-row">
					<text class="label">加入时间</text>
					<text class="value">{{ safeUser.createTime || '暂无' }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import userHomeApi from '@/api/biz/user-home-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const userId = ref('')
	const loading = ref(false)
	const errorText = ref('')
	const user = ref({})
	const themeClass = computed(() => getThemeClass())

	const safeUser = computed(() => ({
		userId: user.value?.userId || userId.value,
		account: user.value?.account || '',
		nickname: user.value?.nickname || user.value?.name || '社区用户',
		avatar: normalizeAvatar(user.value?.avatar),
		signature: user.value?.signature || '',
		college: user.value?.college || '',
		education: user.value?.education || '',
		createTime: user.value?.createTime || '',
		apiCount: Number(user.value?.apiCount) || 0,
		postCount: Number(user.value?.postCount) || 0,
		commentCount: Number(user.value?.commentCount) || 0,
		isSelf: Boolean(user.value?.isSelf),
		canChat: Boolean(user.value?.canChat),
		chatUserId: user.value?.chatUserId || user.value?.userId || userId.value
	}))

	onLoad((options) => {
		applyThemeChrome()
		userId.value = options.userId || ''
		loadUser()
	})

	const normalizeAvatar = (avatar) => {
		const value = (avatar || '').replace(/`/g, '').trim()
		return value || 'https://via.placeholder.com/120x120.png?text=User'
	}

	const loadUser = async () => {
		if (!userId.value) {
			errorText.value = '缺少用户信息'
			return
		}
		loading.value = true
		errorText.value = ''
		try {
			const data = await userHomeApi.detail({ userId: userId.value })
			user.value = data || {}
		} catch (error) {
			console.error('加载用户主页失败:', error)
			errorText.value = '用户资料加载失败，请稍后重试'
		} finally {
			loading.value = false
		}
	}

	const goChat = () => {
		const params = [
			`receiverId=${encodeURIComponent(safeUser.value.chatUserId || '')}`,
			`title=${encodeURIComponent(safeUser.value.nickname || '会话')}`,
			`avatar=${encodeURIComponent(safeUser.value.avatar || '')}`,
			'type=2'
		].join('&')
		uni.navigateTo({
			url: `/pages/msg/detail?${params}`
		})
	}
</script>

<style lang="scss" scoped>
	.user-home {
		min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
		background:
			radial-gradient(circle at 90% 0%, rgba(37, 99, 235, 0.2), transparent 34%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.state-card,
	.hero-card,
	.stat-grid,
	.info-card {
		border: 1rpx solid rgba(226, 232, 240, 0.96);
		border-radius: 32rpx;
		background: rgba(255, 255, 255, 0.96);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, 0.08);
	}

	.state-card {
		min-height: 360rpx;
		padding: 40rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 18rpx;
		color: #64748b;
		font-size: 27rpx;
	}

	.state-card.error {
		color: #ef4444;
	}

	.hero-card {
		padding: 34rpx;
		display: flex;
		align-items: center;
		gap: 22rpx;
		background:
			radial-gradient(circle at top right, rgba(14, 165, 233, 0.18), transparent 38%),
			linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(239, 246, 255, 0.94));
	}

	.avatar {
		width: 118rpx;
		height: 118rpx;
		border-radius: 36rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.hero-main {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 10rpx;
	}

	.nickname {
		font-size: 38rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.signature {
		font-size: 25rpx;
		line-height: 1.6;
		color: #64748b;
	}

	.chat-btn {
		margin: 0;
		border-radius: 999rpx;
		background: #2563eb;
		color: #ffffff;
		font-size: 24rpx;
	}

	.stat-grid {
		margin-top: 24rpx;
		padding: 24rpx;
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 18rpx;
	}

	.stat-item {
		padding: 22rpx 12rpx;
		border-radius: 24rpx;
		background: #f8fafc;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 8rpx;
	}

	.stat-num {
		font-size: 36rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.stat-label {
		font-size: 23rpx;
		color: #64748b;
	}

	.info-card {
		margin-top: 24rpx;
		padding: 8rpx 28rpx;
	}

	.info-row {
		padding: 26rpx 0;
		border-bottom: 1rpx solid #e2e8f0;
		display: flex;
		justify-content: space-between;
		gap: 24rpx;

		&:last-child {
			border-bottom: none;
		}
	}

	.label {
		font-size: 25rpx;
		color: #94a3b8;
		flex-shrink: 0;
	}

	.value {
		font-size: 26rpx;
		font-weight: 700;
		color: #1e293b;
		text-align: right;
		word-break: break-word;
	}
</style>
