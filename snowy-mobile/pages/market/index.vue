<template>
	<view class="market-page" :class="themeClass">
		<z-paging ref="paging" v-model="apiList" @query="queryList" :auto="true">
			<template #top>
				<view class="search-panel">
					<uni-search-bar
						v-model="searchKeyword"
						@confirm="search"
						@clear="clearSearch"
						placeholder="搜索 API 名称、功能或关键词">
					</uni-search-bar>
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

			<view class="api-card-list">
				<view v-for="(item, index) in apiList" :key="index" class="api-card" @tap="goDetail(item)">
					<view class="card-header">
						<view class="cover-wrap">
							<image :src="imageSrc(item)" class="api-image" mode="aspectFill"></image>
							<text v-if="item.protocolType === 1" class="method-pill mcp-pill">MCP</text>
							<text v-else class="method-pill">{{ item.requestMethod || 'API' }}</text>
						</view>
						<view class="api-info">
							<view class="api-title">{{ item.apiName }}</view>
							<view class="api-desc snowy-text-ellipsis-2">{{ item.shortDesc }}</view>
						</view>
					</view>
					<view class="card-footer">
						<view class="tags-container">
							<uni-tag v-for="(tag, tIndex) in parseTags(item.tags)" :key="tIndex" :text="tag" size="small" type="primary" class="api-tag"></uni-tag>
							<text v-if="!parseTags(item.tags).length" class="empty-tag">暂无标签</text>
						</view>
						<text class="detail-link">查看详情</text>
					</view>
				</view>
			</view>
		</z-paging>
			<publish-btn />
	</view>
</template>

<script setup>
	import { computed, ref, onMounted } from 'vue'
	import apiMarketApi from '@/api/biz/api-market-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'
import PublishBtn from '@/components/publish-btn/publish-btn.vue'

	const paging = ref(null)
	const apiList = ref([])
	const categories = ref([{ name: '推荐', value: 'recommend' }, { name: '全部', value: '' }])
	const currentCategoryIndex = ref(0)
	const searchKeyword = ref('')
	const currentCategoryId = ref('recommend')
	const fallbackCover = 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=900&q=80'
	const themeClass = computed(() => getThemeClass())

	const loadCategories = async () => {
		try {
			const res = await apiMarketApi.categoryList()
			// request.js 默认返回 res.data.data
			const categoryDataRaw = Array.isArray(res) ? res : (res?.records || res?.data || [])
			if (categoryDataRaw && categoryDataRaw.length) {
				const categoryData = categoryDataRaw.map(item => ({
					name: item.label,
					value: item.categoryId
				}))
				categories.value = [{ name: '推荐', value: 'recommend' }, { name: '全部', value: '' }, ...categoryData]
			}
		} catch (e) {
			console.error('加载分类失败', e)
		}
	}

	const handleCategoryChange = (e) => {
		currentCategoryIndex.value = e.index
		currentCategoryId.value = categories.value[e.index].value
		paging.value.reload()
	}

	const queryList = async (pageNo, pageSize) => {
		try {
			const params = {
				current: pageNo,
				size: pageSize,
				categoryId: currentCategoryId.value || undefined,
				keyword: searchKeyword.value || undefined
			}
			
			let res
			if (searchKeyword.value) {
				res = await apiMarketApi.apiSearch({ keyword: searchKeyword.value })
			} else if (currentCategoryId.value === 'recommend') {
				res = await apiMarketApi.apiRecommend()
			} else {
				res = await apiMarketApi.apiList(params)
			}
			
			// request.js 默认返回 res.data.data
			let records = []
			if (Array.isArray(res)) {
				records = res
			} else if (res && res.records) {
				records = res.records
			} else if (res && res.data) {
				records = Array.isArray(res.data) ? res.data : (res.data.records || [])
			}
			
			paging.value.complete(records)
		} catch (e) {
			console.error('加载 API 列表失败', e)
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

	const parseTags = (tags) => {
		if (!tags) return []
		if (Array.isArray(tags)) {
			return tags.map(t => typeof t === 'object' ? (t.name || t.label || t.tagName || JSON.stringify(t)) : t)
		}
		if (typeof tags !== 'string') return []
		try {
			const parsed = JSON.parse(tags)
			return Array.isArray(parsed)
				? parsed.map(t => typeof t === 'object' ? (t.name || t.label || t.tagName || JSON.stringify(t)) : t)
				: []
		} catch (e) {
			const cleanTags = tags.replace(/^\[|\]$/g, '').replace(/"/g, '')
			return cleanTags ? cleanTags.split(',').map(t => t.trim()) : []
		}
	}

	const imageSrc = (item) => {
		return item?.img || fallbackCover
	}

	const goDetail = (item) => {
		uni.$snowy.tab.navigateTo(`/pages/market/detail?id=${item.apiId || item.id}`)
	}

	onMounted(() => {
		applyThemeChrome()
		loadCategories()
	})

</script>

<style lang="scss" scoped>
	.market-page {
		min-height: 100vh;
		padding-bottom: 140rpx;
		background:
			radial-gradient(circle at 90% 0%, rgba(96, 165, 250, 0.22), transparent 34%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 44%, #ffffff 100%);
	}

	.search-panel {
		margin: 24rpx 24rpx 16rpx;
		padding: 8rpx;
		border-radius: 28rpx;
		background: rgba(255, 255, 255, 0.9);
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
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
		border-color: transparent;
		color: #ffffff;
		box-shadow: 0 10rpx 22rpx rgba(37, 99, 235, 0.2);
	}

	.api-card-list {
		padding: 24rpx;
	}

	.api-card {
		background-color: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		border-radius: 30rpx;
		padding: 18rpx;
		margin-bottom: 24rpx;
		display: flex;
		flex-direction: column;
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.card-header {
		display: flex;
		gap: 22rpx;
		margin-bottom: 18rpx;
	}

	.cover-wrap {
		position: relative;
		width: 188rpx;
		height: 146rpx;
		flex-shrink: 0;
	}

	.api-image {
		width: 100%;
		height: 100%;
		border-radius: 22rpx;
		background: #dbeafe;
	}

	.method-pill {
		position: absolute;
		left: 12rpx;
		top: 12rpx;
		padding: 6rpx 12rpx;
		border-radius: 999rpx;
		background: rgba(15, 23, 42, 0.72);
		color: #ffffff;
		font-size: 20rpx;
		font-weight: 700;
	}

	.mcp-pill {
		background: linear-gradient(135deg, #059669, #10b981);
		box-shadow: 0 4rpx 12rpx rgba(5, 150, 105, 0.35);
	}

	.api-info {
		flex: 1;
		min-width: 0;
	}

	.api-title {
		font-size: 32rpx;
		line-height: 1.35;
		font-weight: 800;
		color: #111827;
		margin-bottom: 12rpx;
	}

	.api-desc {
		font-size: 25rpx;
		color: #64748b;
		line-height: 1.55;
	}

	.card-footer {
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		gap: 18rpx;
	}

	.tags-container {
		display: flex;
		flex-wrap: wrap;
		gap: 10rpx;
		flex: 1;
	}

	.api-tag {
		margin-right: 4rpx;
	}

	.empty-tag,
	.detail-link {
		font-size: 22rpx;
		color: #94a3b8;
	}

	.detail-link {
		flex-shrink: 0;
		color: #2563eb;
		font-weight: 700;
	}
</style>
