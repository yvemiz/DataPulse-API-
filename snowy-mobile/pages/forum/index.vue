<template>
	<view class="forum-page" :class="themeClass">
		<z-paging ref="paging" v-model="postList" @query="queryList" :auto="true">
			<template #top>
				<view class="search-panel">
					<uni-search-bar v-model="searchKeyword" @confirm="search" @clear="clearSearch" placeholder="搜索帖子标题或经验关键词"></uni-search-bar>
				</view>
				<view class="category-tabs">
					<scroll-view scroll-x class="category-scroll" :show-scrollbar="false">
						<view class="category-track">
							<view
								v-for="(item, index) in categories"
								:key="item.value || index"
								class="category-pill"
								:class="{ active: currentCategoryIndex === index }"
								@tap="handleCategoryChange({ index })">
								{{ item.name }}
							</view>
						</view>
					</scroll-view>
				</view>
			</template>

			<view class="post-list">
				<view v-for="(item, index) in postList" :key="index" class="post-card" @tap="goDetail(item)">
					<view class="post-main">
						<view class="post-header">
							<view class="author-info">
								<image :src="item.authorAvatar" class="author-avatar"></image>
								<text class="author-name">{{ item.author }}</text>
							</view>
							<text class="post-time">{{ item.createTime || '' }}</text>
						</view>
						<view class="post-title">{{ item.title }}</view>
						<view class="post-desc snowy-text-ellipsis-2">{{ item.desc }}</view>
						<view class="post-meta">
							<view class="meta-item">
								<uni-icons type="eye" size="14" color="#999"></uni-icons>
								<text>{{ item.views }}</text>
							</view>
							<view class="meta-item">
								<uni-icons type="hand-up" size="14" color="#999"></uni-icons>
								<text>{{ item.likes }}</text>
							</view>
							<view class="meta-item">
								<uni-icons type="chat" size="14" color="#999"></uni-icons>
								<text>{{ item.comments }}</text>
							</view>
						</view>
					</view>
					<image :src="item.cover || fallbackCover" class="post-cover" mode="aspectFill"></image>
				</view>
			</view>
		</z-paging>
			<publish-btn />
	</view>
</template>

<script setup>
	import { computed, ref, onMounted } from 'vue'
	import forumApi from '@/api/biz/forum-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'
import PublishBtn from '@/components/publish-btn/publish-btn.vue'

	const paging = ref(null)
	const postList = ref([])
	const categories = ref([{ name: '全部', value: '' }])
	const currentCategoryIndex = ref(0)
	const searchKeyword = ref('')
	const currentCategoryId = ref('')
	const fallbackCover = 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=800&q=80'
	const themeClass = computed(() => getThemeClass())

	const loadCategories = async () => {
		try {
			const res = await forumApi.forumCategoryList()
			// request.js 默认返回 res.data.data
			const categoryDataRaw = Array.isArray(res) ? res : (res?.records || res?.data || [])
			if (categoryDataRaw && categoryDataRaw.length) {
				const sortedData = categoryDataRaw.sort((a, b) => (a.sort || 0) - (b.sort || 0))
				const categoryData = sortedData.map(item => ({
					name: item.categoryName,
					value: item.categoryId
				}))
				categories.value = [{ name: '全部', value: '' }, ...categoryData]
			}
		} catch (e) {
			console.error('加载论坛分类失败', e)
		}
	}

	const handleCategoryChange = (e) => {
		currentCategoryIndex.value = e.index
		currentCategoryId.value = categories.value[e.index].value
		paging.value.reload()
	}

	const queryList = async (pageNo, pageSize) => {
		try {
			const res = searchKeyword.value 
				? await forumApi.forumSearch({ title: searchKeyword.value })
				: await forumApi.forumList({
					current: pageNo,
					size: pageSize,
					categoryId: currentCategoryId.value || undefined
				})
			
			// request.js 默认返回 res.data.data
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			const records = rawList.map(item => ({
				id: item.postId || item.id,
				author: item.nickname || item.username || '匿名用户',
				authorAvatar: item.avatar || 'https://via.placeholder.com/48x48.png?text=User',
				title: item.title,
				desc: item.postIntro || (item.content ? item.content.replace(/<[^>]+>/g, '').slice(0, 100) + '...' : ''),
				views: item.viewCount || 0,
				likes: item.likeCount || 0,
				comments: item.commentCount || 0,
				cover: item.postImg || item.cover || '',
				createTime: item.createTime
			}))
			
			paging.value.complete(records)
		} catch (e) {
			console.error('加载帖子列表失败', e)
			paging.value.complete(false)
		}
	}

	const search = () => {
		paging.value.reload()
	}

	const clearSearch = () => {
		searchKeyword.value = ''
		paging.value.reload()
	}

	const goDetail = (item) => {
		uni.$snowy.tab.navigateTo(`/pages/forum/detail?id=${item.id}`)
	}

	onMounted(() => {
		applyThemeChrome()
		loadCategories()
	})

</script>

<style lang="scss" scoped>
	.forum-page {
		min-height: 100vh;
		padding-bottom: 140rpx;
		background:
			radial-gradient(circle at 8% 0%, rgba(14, 165, 233, 0.18), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 46%, #ffffff 100%);
	}

	.search-panel {
		margin: 24rpx 24rpx 16rpx;
		padding: 8rpx;
		border-radius: 28rpx;
		background: rgba(255, 255, 255, 0.92);
		box-shadow: 0 14rpx 34rpx rgba(15, 23, 42, 0.08);
	}

	.category-tabs {
		margin: 0 24rpx;
		border-radius: 28rpx;
		overflow: hidden;
		background-color: rgba(255, 255, 255, 0.94);
		box-shadow: 0 12rpx 28rpx rgba(15, 23, 42, 0.06);
	}

	.category-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.category-track {
		display: inline-flex;
		align-items: center;
		gap: 16rpx;
		min-width: 100%;
		box-sizing: border-box;
		padding: 14rpx 18rpx;
	}

	.category-pill {
		min-width: 126rpx;
		height: 64rpx;
		padding: 0 26rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
		color: #64748b;
		font-size: 26rpx;
		font-weight: 700;
		white-space: nowrap;
	}

	.category-pill.active {
		background: linear-gradient(135deg, #0f766e, #14b8a6);
		border-color: transparent;
		color: #ffffff;
		box-shadow: 0 10rpx 22rpx rgba(20, 184, 166, 0.2);
	}

	.post-list {
		padding: 24rpx;
	}

	.post-card {
		background-color: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		border-radius: 30rpx;
		padding: 22rpx;
		margin-bottom: 24rpx;
		display: flex;
		gap: 22rpx;
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.post-main {
		flex: 1;
		min-width: 0;
	}

	.post-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12rpx;
	}

	.author-info {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.author-avatar {
		width: 46rpx;
		height: 46rpx;
		border-radius: 50%;
		background: #dbeafe;
	}

	.author-name {
		font-size: 24rpx;
		font-weight: 700;
		color: #334155;
	}

	.post-time {
		font-size: 22rpx;
		color: #9ca3af;
	}

	.post-title {
		font-size: 32rpx;
		line-height: 1.35;
		font-weight: 800;
		color: #111827;
		margin-bottom: 12rpx;
	}

	.post-desc {
		font-size: 26rpx;
		color: #64748b;
		line-height: 1.6;
		margin-bottom: 18rpx;
	}

	.post-meta {
		display: flex;
		gap: 24rpx;
	}

	.meta-item {
		display: flex;
		align-items: center;
		gap: 6rpx;
		font-size: 22rpx;
		color: #64748b;
	}

	.post-cover {
		width: 188rpx;
		height: 154rpx;
		border-radius: 24rpx;
		flex-shrink: 0;
		align-self: center;
		background: #dbeafe;
	}
</style>
