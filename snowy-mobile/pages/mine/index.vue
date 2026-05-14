<template>
	<view class="mine-page" :class="themeClass">
		<view class="account-card">
			<view class="account-top">
				<image v-if="profile.avatar" :src="profile.avatar" class="avatar" mode="aspectFill"></image>
				<view v-else class="avatar avatar-fallback">{{ avatarText }}</view>
				<view class="account-copy">
					<view class="hello">欢迎回来</view>
					<view class="name snowy-text-ellipsis">{{ profile.nickname || profile.name || 'DataPulse 用户' }}</view>
					<view class="signature snowy-text-ellipsis">{{ profile.signature || '把 API 能力和社区经验沉淀下来' }}</view>
				</view>
				<view class="edit-pill" @tap="handleToEditInfo">编辑</view>
			</view>

			<view class="account-meta">
				<view class="meta-chip">{{ profile.account || 'Developer' }}</view>
				<view v-if="profile.college" class="meta-chip">{{ profile.college }}</view>
				<view v-if="profile.education" class="meta-chip">{{ profile.education }}</view>
			</view>
		</view>

		<view class="stats-row">
			<view v-for="item in statsCards" :key="item.type" class="stat-card readonly">
				<view class="stat-value">{{ item.value }}</view>
				<view class="stat-label">{{ item.label }}</view>
			</view>
		</view>

		<view class="publish-card">
			<view>
				<view class="publish-title">今天要发布什么？</view>
				<view class="publish-sub">快速提交 API 或发起论坛讨论</view>
			</view>
			<view class="publish-actions">
				<button size="mini" class="publish-btn api" @tap="uniNavigate('/pages/market/publish')">API</button>
				<button size="mini" class="publish-btn forum" @tap="uniNavigate('/pages/forum/publish')">帖子</button>
			</view>
		</view>

		<view class="nav-grid">
			<view v-for="item in navItems" :key="item.title" class="nav-card" @tap="item.action">
				<view class="nav-icon" :class="item.color">
					<uni-icons :type="item.icon" size="22" :color="item.iconColor"></uni-icons>
				</view>
				<view class="nav-title">{{ item.title }}</view>
				<view class="nav-desc">{{ item.desc }}</view>
			</view>
		</view>

		<view class="recent-card">
			<view class="section-head">
				<view>
					<view class="section-title">最近动态</view>
					<view class="section-sub">优先显示最近发布和评论</view>
				</view>
				<text class="refresh-text" @tap="refreshAll">刷新</text>
			</view>

			<view v-if="loading" class="empty-state">正在同步个人中心...</view>
			<view v-else-if="!recentItems.length" class="empty-state">暂无动态，去发布一些内容吧</view>
			<view v-else class="activity-list">
				<view v-for="item in recentItems" :key="item.key" class="activity-item" @tap="openRecent(item)">
					<view class="activity-dot" :class="item.type"></view>
					<view class="activity-main">
						<view class="activity-title snowy-text-ellipsis">{{ item.title }}</view>
						<view class="activity-desc snowy-text-ellipsis">{{ item.desc }}</view>
					</view>
					<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
				</view>
			</view>
		</view>

		<view class="settings-card">
			<view class="setting-item" @tap="handleToInfo">
				<view class="setting-left">
					<uni-icons type="person-filled" size="20" color="#2563eb"></uni-icons>
					<text>个人信息</text>
				</view>
				<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
			</view>
			<view class="setting-item" @tap="handleToPwd">
				<view class="setting-left">
					<uni-icons type="locked-filled" size="20" color="#ef4444"></uni-icons>
					<text>修改密码</text>
				</view>
				<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
			</view>
			<view class="setting-item" @tap="handleToggleTheme">
				<view class="setting-left">
					<uni-icons type="gear-filled" size="20" color="#2563eb"></uni-icons>
					<text>夜间模式</text>
				</view>
				<switch :checked="isDarkMode" color="#2563eb" @tap.stop="handleToggleTheme" />
			</view>
			<view class="setting-item danger" @tap="handleLogout">
				<view class="setting-left">
					<uni-icons type="paperplane-filled" size="20" color="#f59e0b"></uni-icons>
					<text>退出登录</text>
				</view>
				<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
			</view>
		</view>

			<publish-btn />
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
	import store from '@/store/index'
	import config from '@/config'
	import userCenterApi from '@/api/biz/user-center-api'
	import { applyThemeChrome, getThemeClass, toggleThemeMode } from '@/utils/theme'
import PublishBtn from '@/components/publish-btn/publish-btn.vue'

	const loading = ref(false)
	const profile = ref({})
	const stat = ref({ apiCount: 0, postCount: 0, subscribeCount: 0, commentCount: 0 })
	const myApis = ref([])
	const myPosts = ref([])
	const myComments = ref([])

	const storeUserInfo = computed(() => store.getters.userInfo || {})
	const isDarkMode = computed(() => store.getters.isDarkMode)
	const themeClass = computed(() => getThemeClass())
	const avatarText = computed(() => String(profile.value.nickname || profile.value.name || 'DP').slice(0, 2).toUpperCase())

	const statsCards = computed(() => [
		{ type: 'api', label: 'API', value: stat.value.apiCount || 0 },
		{ type: 'post', label: '帖子', value: stat.value.postCount || 0 },
		{ type: 'subscribe', label: '订阅', value: stat.value.subscribeCount || 0 },
		{ type: 'comment', label: '评论', value: stat.value.commentCount || 0 }
	])

	const navItems = computed(() => [
		{
			title: '我的 API',
			desc: '查看发布状态',
			icon: 'paperplane-filled',
			color: 'blue',
			iconColor: '#2563eb',
			action: () => goCenterList('api')
		},
		{
			title: '我的帖子',
			desc: '管理社区内容',
			icon: 'chatboxes-filled',
			color: 'green',
			iconColor: '#10b981',
			action: () => goCenterList('post')
		},
		{
			title: '我的订阅',
			desc: '查看 API 订阅',
			icon: 'star-filled',
			color: 'orange',
			iconColor: '#f59e0b',
			action: () => goCenterList('subscribe')
		},
		{
			title: '我的评论',
			desc: '回看互动记录',
			icon: 'chat-filled',
			color: 'red',
			iconColor: '#ef4444',
			action: () => goCenterList('comment')
		}
	])

	const recentItems = computed(() => {
		const apiItems = myApis.value.slice(0, 1).map(item => ({
			key: `api-${item.apiId}`,
			type: 'api',
			title: item.apiName || '未命名 API',
			desc: item.shortDesc || 'API 最近发布',
			id: item.apiId
		}))
		const postItems = myPosts.value.slice(0, 1).map(item => ({
			key: `post-${item.postId}`,
			type: 'post',
			title: item.title || '未命名帖子',
			desc: item.postIntro || '论坛最近发布',
			id: item.postId
		}))
		const commentItems = myComments.value.slice(0, 2).map(item => ({
			key: `comment-${item.commentId}`,
			type: 'comment',
			title: item.content || '评论内容',
			desc: item.targetTitle || '最近评论',
			targetId: item.targetId,
			commentType: item.type
		}))
		return [...apiItems, ...postItems, ...commentItems]
	})

	const normalizeList = (res) => {
		if (Array.isArray(res)) return res
		if (Array.isArray(res?.records)) return res.records
		if (Array.isArray(res?.data)) return res.data
		if (Array.isArray(res?.data?.records)) return res.data.records
		return []
	}

	const normalizeProfile = (data) => {
		const fallback = storeUserInfo.value || {}
		profile.value = {
			...fallback,
			...(data || {}),
			avatar: (data?.avatar || fallback.avatar || '').replace(/`/g, '').trim()
		}
	}

	const refreshAll = async () => {
		loading.value = true
		try {
			const [profileData, statData, apiData, postData, commentData] = await Promise.all([
				userCenterApi.getUserProfile(),
				userCenterApi.getUserCenterStat(),
				userCenterApi.getMyApiList({ current: 1, size: 2 }),
				userCenterApi.getMyPostList({ current: 1, size: 2 }),
				userCenterApi.getMyCommentList({ current: 1, size: 3 })
			])
			normalizeProfile(profileData)
			stat.value = {
				apiCount: statData?.apiCount || 0,
				postCount: statData?.postCount || 0,
				subscribeCount: statData?.subscribeCount || 0,
				commentCount: statData?.commentCount || 0
			}
			myApis.value = normalizeList(apiData)
			myPosts.value = normalizeList(postData)
			myComments.value = normalizeList(commentData)
			if (profileData) {
				store.commit('SET_userInfo', { ...storeUserInfo.value, ...profileData })
			}
		} catch (error) {
			console.error('加载个人中心失败:', error)
			normalizeProfile()
			uni.$snowy.modal.msg('个人中心数据加载失败')
		} finally {
			loading.value = false
		}
	}

	const goCenterList = (type) => {
		uni.navigateTo({ url: `/pages/mine/center/list?type=${type}` })
	}

	const openRecent = (item) => {
		if (item.type === 'api' && item.id) {
			uni.navigateTo({ url: `/pages/market/detail?id=${item.id}` })
			return
		}
		if (item.type === 'post' && item.id) {
			uni.navigateTo({ url: `/pages/forum/detail?id=${item.id}` })
			return
		}
		if (item.type === 'comment') {
			if (item.commentType === 1 && item.targetId) {
				uni.navigateTo({ url: `/pages/market/detail?id=${item.targetId}` })
				return
			}
			if (item.commentType === 2 && item.targetId) {
				uni.navigateTo({ url: `/pages/forum/detail?id=${item.targetId}` })
			}
		}
	}

	const uniNavigate = (url) => {
		uni.navigateTo({ url })
	}

	const handleToInfo = () => uniNavigate('/pages/mine/info/index')
	const handleToEditInfo = () => uniNavigate('/pages/mine/info/edit')
	const handleToPwd = () => uniNavigate('/pages/mine/pwd/index')
	const handleToggleTheme = () => {
		const mode = toggleThemeMode()
		uni.$snowy.modal.msg(mode === 'dark' ? '已开启夜间模式' : '已关闭夜间模式')
	}

	const handleLogout = () => {
		uni.$snowy.modal.confirm('确定注销并退出系统吗？').then(() => {
			store.dispatch('LogOut').then(() => {}).finally(() => {
				uni.$snowy.tab.reLaunch(config.NO_TOKEN_BACK_URL)
			})
		})
	}

	onShow(() => {
		applyThemeChrome()
		refreshAll()
	})

	onPullDownRefresh(async () => {
		await refreshAll()
		uni.stopPullDownRefresh()
	})
</script>

<style lang="scss" scoped>
	.mine-page {
		min-height: 100vh;
		padding: 24rpx;
		padding-bottom: 140rpx;
		box-sizing: border-box;
		background:
			radial-gradient(circle at 86% 0%, rgba(14, 165, 233, 0.2), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.account-card,
	.stat-card,
	.publish-card,
	.nav-card,
	.recent-card,
	.settings-card {
		border: 1rpx solid rgba(226, 232, 240, 0.92);
		background: rgba(255, 255, 255, 0.96);
		box-shadow: 0 18rpx 42rpx rgba(15, 23, 42, 0.08);
	}

	.account-card {
		padding: 32rpx;
		border-radius: 36rpx;
		color: #ffffff;
		background:
			radial-gradient(circle at top right, rgba(125, 211, 252, 0.3), transparent 36%),
			linear-gradient(135deg, #2563eb, #0f172a);
	}

	.account-top {
		display: flex;
		align-items: center;
		gap: 22rpx;
	}

	.avatar {
		width: 124rpx;
		height: 124rpx;
		border-radius: 38rpx;
		border: 4rpx solid rgba(255, 255, 255, 0.72);
		background: rgba(255, 255, 255, 0.18);
		flex-shrink: 0;
	}

	.avatar-fallback {
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 36rpx;
		font-weight: 900;
	}

	.account-copy {
		flex: 1;
		min-width: 0;
	}

	.hello {
		font-size: 22rpx;
		color: rgba(226, 232, 240, 0.84);
	}

	.name {
		margin-top: 6rpx;
		font-size: 40rpx;
		font-weight: 900;
	}

	.signature {
		margin-top: 8rpx;
		font-size: 24rpx;
		color: rgba(226, 232, 240, 0.86);
	}

	.edit-pill {
		padding: 10rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.15);
		border: 1rpx solid rgba(255, 255, 255, 0.24);
		font-size: 22rpx;
		flex-shrink: 0;
	}

	.account-meta {
		margin-top: 24rpx;
		display: flex;
		flex-wrap: wrap;
		gap: 10rpx;
	}

	.meta-chip {
		padding: 6rpx 14rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.16);
		font-size: 21rpx;
		color: #e2e8f0;
	}

	.stats-row {
		margin-top: 20rpx;
		display: grid;
		grid-template-columns: repeat(4, minmax(0, 1fr));
		gap: 12rpx;
	}

	.stat-card {
		border-radius: 28rpx;
		padding: 20rpx 8rpx;
		text-align: center;
	}

	.stat-card.readonly {
		pointer-events: none;
	}

	.stat-value {
		font-size: 34rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.stat-label {
		margin-top: 6rpx;
		font-size: 22rpx;
		color: #64748b;
	}

	.publish-card {
		margin-top: 22rpx;
		padding: 28rpx;
		border-radius: 32rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 18rpx;
	}

	.publish-title {
		font-size: 30rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.publish-sub {
		margin-top: 6rpx;
		font-size: 23rpx;
		color: #64748b;
	}

	.publish-actions {
		display: flex;
		gap: 12rpx;
		flex-shrink: 0;
	}

	.publish-btn {
		margin: 0;
		border-radius: 999rpx;
		color: #ffffff;
		font-weight: 800;
	}

	.publish-btn.api { background: #2563eb; }
	.publish-btn.forum { background: #f59e0b; }

	.nav-grid {
		margin-top: 22rpx;
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 16rpx;
	}

	.nav-card {
		border-radius: 30rpx;
		padding: 24rpx;
	}

	.nav-icon {
		width: 72rpx;
		height: 72rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.nav-icon.blue { background: #eff6ff; }
	.nav-icon.green { background: #ecfdf5; }
	.nav-icon.orange { background: #fffbeb; }
	.nav-icon.red { background: #fef2f2; }

	.nav-title {
		margin-top: 18rpx;
		font-size: 29rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.nav-desc {
		margin-top: 6rpx;
		font-size: 23rpx;
		color: #64748b;
	}

	.recent-card,
	.settings-card {
		margin-top: 22rpx;
		border-radius: 32rpx;
		padding: 26rpx;
	}

	.section-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 18rpx;
		margin-bottom: 18rpx;
	}

	.section-title {
		font-size: 31rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.section-sub {
		margin-top: 4rpx;
		font-size: 23rpx;
		color: #94a3b8;
	}

	.refresh-text {
		font-size: 24rpx;
		color: #2563eb;
		font-weight: 800;
	}

	.empty-state {
		padding: 40rpx 20rpx;
		border-radius: 24rpx;
		background: #f8fafc;
		color: #94a3b8;
		text-align: center;
		font-size: 25rpx;
	}

	.activity-list {
		display: flex;
		flex-direction: column;
		gap: 14rpx;
	}

	.activity-item {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 18rpx;
		border-radius: 24rpx;
		background: #f8fafc;
	}

	.activity-dot {
		width: 18rpx;
		height: 18rpx;
		border-radius: 50%;
		flex-shrink: 0;
		background: #2563eb;
	}

	.activity-dot.post { background: #10b981; }
	.activity-dot.comment { background: #f59e0b; }

	.activity-main {
		flex: 1;
		min-width: 0;
	}

	.activity-title {
		font-size: 26rpx;
		font-weight: 800;
		color: #334155;
	}

	.activity-desc {
		margin-top: 4rpx;
		font-size: 22rpx;
		color: #94a3b8;
	}

	.setting-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 18rpx;
		padding: 24rpx 0;
		border-bottom: 1rpx solid #e2e8f0;
	}

	.setting-item:last-child {
		border-bottom: none;
	}

	.setting-left {
		display: flex;
		align-items: center;
		gap: 14rpx;
		font-size: 28rpx;
		font-weight: 800;
		color: #334155;
	}

	.setting-item.danger .setting-left {
		color: #b45309;
	}
</style>
