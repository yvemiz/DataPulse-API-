<template>
	<view class="center-page" :class="themeClass">
		<view class="top-card">
			<view>
				<view class="top-kicker">My Center</view>
				<view class="top-title">{{ pageConfig.title }}</view>
			</view>
			<button v-if="pageType === 'api'" size="mini" class="top-btn" @tap="uniNavigate('/pages/market/publish')">新建</button>
			<button v-if="pageType === 'post'" size="mini" class="top-btn" @tap="uniNavigate('/pages/forum/publish')">发帖</button>
		</view>

		<view class="paging-area">
			<z-paging ref="paging" v-model="records" @query="queryList" :auto="true" :fixed="false">
				<view class="list-wrap">
					<view v-for="item in records" :key="itemKey(item)" class="content-card" @tap="openItem(item)">
						<image v-if="pageType === 'api' || pageType === 'subscribe'" :src="item.img || fallbackCover" class="cover" mode="aspectFill"></image>
						<view class="main">
							<view class="topline">
								<text class="pill" :class="pageType">{{ statusText(item) }}</text>
								<text>{{ timeText(item) }}</text>
							</view>
							<view class="title snowy-text-ellipsis">{{ titleText(item) }}</view>
							<view class="desc snowy-text-ellipsis-2">{{ descText(item) }}</view>
							<view class="meta">
								<text v-for="meta in metaList(item)" :key="meta">{{ meta }}</text>
							</view>
						</view>
					</view>
				</view>
			</z-paging>
		</view>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import userCenterApi from '@/api/biz/user-center-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const pageType = ref('api')
	const paging = ref()
	const records = ref([])
	const fallbackCover = 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=600&q=80'
	const themeClass = computed(() => getThemeClass())

	const configMap = {
		api: { title: '我的 API', loader: userCenterApi.getMyApiList },
		post: { title: '我的帖子', loader: userCenterApi.getMyPostList },
		subscribe: { title: '我的订阅', loader: userCenterApi.getMySubscribeList },
		comment: { title: '我的评论', loader: userCenterApi.getMyCommentList }
	}

	const pageConfig = computed(() => configMap[pageType.value] || configMap.api)

	onLoad((options) => {
		applyThemeChrome()
		pageType.value = options.type || 'api'
		uni.setNavigationBarTitle({ title: pageConfig.value.title })
	})

	const normalizeList = (res) => {
		if (Array.isArray(res)) return res
		if (Array.isArray(res?.records)) return res.records
		if (Array.isArray(res?.data)) return res.data
		if (Array.isArray(res?.data?.records)) return res.data.records
		return []
	}

	const queryList = async (pageNo, pageSize) => {
		try {
			const res = await pageConfig.value.loader({ current: pageNo, size: pageSize })
			paging.value.complete(normalizeList(res))
		} catch (error) {
			console.error('加载个人中心列表失败:', error)
			paging.value.complete(false)
		}
	}

	const formatDate = (value) => {
		return value ? String(value).slice(0, 10) : ''
	}

	const stripHtml = (value) => {
		return value ? String(value).replace(/<[^>]+>/g, '') : ''
	}

	const auditStatusText = (status) => {
		const map = { 0: '待审核', 1: '审核通过', 2: '审核拒绝' }
		return map[status] || '状态'
	}

	const apiStatusText = (status) => {
		const map = { 0: '待发布', 1: '已上架', 2: '已下架' }
		return map[status] || '状态'
	}

	const itemKey = (item) => {
		return item.apiId || item.postId || item.subscribeId || item.commentId || JSON.stringify(item)
	}

	const titleText = (item) => {
		if (pageType.value === 'api') return item.apiName || '未命名 API'
		if (pageType.value === 'post') return item.title || '未命名帖子'
		if (pageType.value === 'subscribe') return item.apiName || '未命名 API'
		return item.targetTitle || '评论记录'
	}

	const descText = (item) => {
		if (pageType.value === 'api') return item.shortDesc || '暂无简介'
		if (pageType.value === 'post') return item.postIntro || stripHtml(item.content) || '暂无简介'
		if (pageType.value === 'subscribe') return item.shortDesc || '暂无订阅说明'
		return item.content || '暂无评论内容'
	}

	const statusText = (item) => {
		if (pageType.value === 'api' || pageType.value === 'post') return auditStatusText(item.auditStatus)
		if (pageType.value === 'subscribe') return item.status === 1 ? '有效' : '已失效'
		return item.type === 1 ? 'API 评论' : '帖子评论'
	}

	const timeText = (item) => {
		return formatDate(item.createTime || item.subscribeTime || item.expireTime)
	}

	const metaList = (item) => {
		if (pageType.value === 'api') return [`调用 ${item.callCount || 0}`, `订阅 ${item.subscribeCount || 0}`, apiStatusText(item.status)]
		if (pageType.value === 'post') return [`阅读 ${item.viewCount || 0}`, `点赞 ${item.likeCount || 0}`, `评论 ${item.commentCount || 0}`]
		if (pageType.value === 'subscribe') return [`到期 ${formatDate(item.expireTime) || '未设置'}`]
		return [`点赞 ${item.likeCount || 0}`]
	}

	const openItem = (item) => {
		if (pageType.value === 'api' && item.apiId) {
			uniNavigate(`/pages/market/detail?id=${item.apiId}`)
			return
		}
		if (pageType.value === 'post' && item.postId) {
			uniNavigate(`/pages/forum/detail?id=${item.postId}`)
			return
		}
		if (pageType.value === 'subscribe' && item.apiId) {
			uniNavigate(`/pages/market/detail?id=${item.apiId}`)
			return
		}
		if (pageType.value === 'comment') {
			if (item.type === 1 && item.targetId) uniNavigate(`/pages/market/detail?id=${item.targetId}`)
			if (item.type === 2 && item.targetId) uniNavigate(`/pages/forum/detail?id=${item.targetId}`)
		}
	}

	const uniNavigate = (url) => {
		uni.navigateTo({ url })
	}
</script>

<style lang="scss" scoped>
	.center-page {
		height: 100vh;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		overflow: hidden;
		background:
			radial-gradient(circle at 90% 0%, rgba(37, 99, 235, 0.16), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.top-card {
		margin: 24rpx;
		padding: 30rpx;
		border-radius: 34rpx;
		background:
			radial-gradient(circle at top right, rgba(125, 211, 252, 0.26), transparent 34%),
			linear-gradient(135deg, #2563eb, #0f172a);
		color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: space-between;
		flex-shrink: 0;
	}

	.top-kicker {
		font-size: 22rpx;
		color: rgba(226, 232, 240, 0.86);
	}

	.top-title {
		margin-top: 8rpx;
		font-size: 40rpx;
		font-weight: 900;
	}

	.top-btn {
		margin: 0;
		border-radius: 999rpx;
		background: #ffffff;
		color: #2563eb;
		font-weight: 800;
	}

	.paging-area {
		flex: 1;
		min-height: 0;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.list-wrap {
		padding: 0 24rpx calc(72rpx + env(safe-area-inset-bottom));
	}

	.content-card {
		margin-bottom: 20rpx;
		padding: 22rpx;
		border-radius: 30rpx;
		border: 1rpx solid rgba(226, 232, 240, 0.94);
		background: rgba(255, 255, 255, 0.98);
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
		display: flex;
		gap: 20rpx;
	}

	.cover {
		width: 148rpx;
		height: 128rpx;
		border-radius: 24rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.main {
		flex: 1;
		min-width: 0;
	}

	.topline,
	.meta {
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 12rpx;
		font-size: 22rpx;
		color: #94a3b8;
	}

	.pill {
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		background: #dbeafe;
		color: #2563eb;
		font-weight: 800;
	}

	.pill.post { background: #dcfce7; color: #16a34a; }
	.pill.subscribe { background: #fef3c7; color: #d97706; }
	.pill.comment { background: #fee2e2; color: #dc2626; }

	.title {
		margin-top: 10rpx;
		font-size: 30rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.desc {
		margin-top: 8rpx;
		font-size: 25rpx;
		line-height: 1.55;
		color: #64748b;
	}

	.meta {
		margin-top: 14rpx;
	}
</style>
