<template>
	<view class="detail-page" :class="themeClass">
		<view class="detail-header">
			<view class="tab-container">
				<view class="tab-item" :class="{ active: activeTab === 'intro' }" @tap="activeTab = 'intro'">接口介绍</view>
				<view class="tab-item" :class="{ active: activeTab === 'doc' }" @tap="activeTab = 'doc'">接口文档</view>
			</view>
			<button class="apply-btn" :class="{ subscribed: isSubscribed }" :loading="subscribing" @tap="toggleSubscribe">
				{{ isSubscribed ? '已订阅' : '订阅 API' }}
			</button>
		</view>

		<scroll-view scroll-y class="content-scroll">
			<!-- 接口介绍 -->
			<view v-if="activeTab === 'intro'" class="intro-section">
				<!-- API 顶部概览 -->
				<view class="api-overview">
					<image :src="detailData.img" class="api-large-image" mode="aspectFill"></image>
					<view class="api-main-info">
						<text class="api-title">{{ detailData.apiName || '加载中...' }}</text>
						<view class="tags-row">
							<uni-tag v-for="(tag, index) in detailData.parsedTags" :key="index" :text="tag" size="small" type="primary" class="detail-tag"></uni-tag>
						</view>
					</view>
				</view>

				<view class="feature-card">
					<view class="feature-item">
						<text class="feature-label">协议类型</text>
						<view class="protocol-tag-row">
							<text v-if="detailData.protocolType === 1" class="mcp-tag">MCP 服务</text>
							<text v-else class="rest-tag">REST API</text>
						</view>
					</view>
					<view v-if="detailData.protocolType === 1" class="feature-item">
						<text class="feature-label">Server URL</text>
						<text class="feature-value mono" style="word-break:break-all">{{ detailData.mcpServerUrl || '暂无数据' }}</text>
					</view>
					<view v-else class="feature-item">
						<text class="feature-label">请求方式</text>
						<text class="feature-value">{{ detailData.requestMethod || '暂无数据' }}</text>
					</view>
					<view class="feature-item">
						<text class="feature-label">API描述</text>
						<text class="feature-value">{{ detailData.shortDesc || '暂无描述' }}</text>
					</view>
					<view v-if="detailData.protocolType !== 1" class="feature-item">
						<text class="feature-label">返回格式</text>
						<text class="feature-value">{{ detailData.responseType || '暂无数据' }}</text>
					</view>
					<view v-if="detailData.protocolType !== 1" class="feature-item">
						<text class="feature-label">接口地址</text>
						<text class="feature-value">{{ detailData.callUrl || '暂无数据' }}</text>
					</view>
				</view>

				<view class="scene-section" v-if="detailData.parsedScenarios && detailData.parsedScenarios.length">
					<view class="section-title">应用场景</view>
					<view class="scene-list">
					<view v-for="(item, index) in detailData.parsedScenarios" :key="index" class="scene-card">
							<view class="scene-card-title">{{ item.title }}</view>
							<view class="scene-card-desc">{{ item.desc }}</view>
						</view>
					</view>
				</view>

				<view class="scene-section" v-if="detailData.protocolType === 1 && detailData.mcpTools?.length">
					<view class="section-title">MCP Tools ({{ detailData.mcpTools.length }})</view>
					<view class="scene-list">
						<view v-for="(tool, index) in detailData.mcpTools" :key="index" class="scene-card">
							<view class="scene-card-title">{{ tool.name || '未命名 Tool' }}</view>
							<view class="scene-card-desc">{{ tool.description || '暂无描述' }}</view>
							<pre v-if="tool.input_schema" class="mcp-schema">{{ JSON.stringify(tool.input_schema, null, 2) }}</pre>
						</view>
					</view>
				</view>

				<view class="comment-section">
					<view class="comment-header">
						<text class="section-title">评论列表</text>
						<button class="comment-btn" @tap="openComment">撰写评论</button>
					</view>
					<view class="comment-list">
						<view v-for="c in comments" :key="c.id" class="comment-item">
							<image :src="c.avatarUrl || 'https://via.placeholder.com/48x48.png?text=' + c.initial" class="comment-avatar" @tap="openUserHome(c.userId)"></image>
							<view class="comment-body">
								<view class="comment-meta">
									<text class="comment-author">{{ c.author }}</text>
									<text class="comment-date">{{ c.date }}</text>
								</view>
								<view class="comment-content">{{ c.content }}</view>
								<view class="comment-actions">
									<text class="reply-btn" @tap.stop="openReply(c)">回复</text>
									<view class="like-row" @tap.stop="toggleLike(c)">
										<uni-icons :type="c.liked ? 'hand-up-filled' : 'hand-up'" size="16" :color="c.liked ? '#2563eb' : '#999'"></uni-icons>
										<text class="like-text" :class="{ active: c.liked }">{{ c.likes || '点赞' }}</text>
									</view>
								</view>
								
								<!-- 子评论回复列表 -->
								<view v-if="c.replies && c.replies.length" class="replies-list">
									<view v-for="reply in c.replies" :key="reply.id" class="reply-item">
										<view class="reply-header">
											<text class="reply-author">
												{{ reply.author }}
												<text v-if="reply.replyTo" class="reply-target">回复 @{{ reply.replyTo }}</text>
											</text>
											<text class="reply-date">{{ reply.date }}</text>
										</view>
										<view class="reply-content">{{ reply.content }}</view>
										<view class="comment-actions compact">
											<text class="reply-btn" @tap.stop="openReply(reply)">回复</text>
											<view class="like-row" @tap.stop="toggleLike(reply)">
												<uni-icons :type="reply.liked ? 'hand-up-filled' : 'hand-up'" size="16" :color="reply.liked ? '#2563eb' : '#999'"></uni-icons>
												<text class="like-text" :class="{ active: reply.liked }">{{ reply.likes || '点赞' }}</text>
											</view>
										</view>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>

			<!-- 接口文档 -->
			<view v-else class="doc-section">
				<!-- MCP 文档 -->
				<template v-if="detailData.protocolType === 1">
					<view class="doc-card">
						<view class="doc-title">{{ detailData.apiName || 'MCP 服务文档' }}</view>
						<view class="doc-info-item">
							<text class="doc-label">协议</text>
							<text class="doc-value">MCP (Model Context Protocol)</text>
						</view>
						<view class="doc-info-item">
							<text class="doc-label">传输方式</text>
							<text class="doc-value">SSE (Server-Sent Events)</text>
						</view>
						<view class="doc-info-item">
							<text class="doc-label">Server URL</text>
							<view class="copy-row">
								<text class="mono">{{ detailData.mcpServerUrl || '暂无' }}</text>
								<text class="copy-btn" @tap="copy(detailData.mcpServerUrl)">复制</text>
							</view>
						</view>
					</view>

					<view class="table-section" v-if="detailData.mcpTools?.length">
						<view class="section-title">可用工具 ({{ detailData.mcpTools.length }})</view>
						<view v-for="(tool, index) in detailData.mcpTools" :key="index" style="margin-bottom:20rpx;padding:24rpx;border-radius:24rpx;background:#f8fafc;border:1rpx solid #e2e8f0;">
							<view style="font-size:28rpx;font-weight:700;margin-bottom:8rpx;">{{ tool.name || '未命名 Tool' }}</view>
							<text style="font-size:24rpx;color:#606266;">{{ tool.description || '暂无描述' }}</text>
							<pre v-if="tool.input_schema" style="margin-top:12rpx;padding:16rpx;background:#1e293b;color:#e2e8f0;border-radius:16rpx;font-size:22rpx;overflow-x:auto;white-space:pre-wrap;">{{ JSON.stringify(tool.input_schema, null, 2) }}</pre>
						</view>
					</view>

					<view class="detail-card">
						<view class="section-title">服务详细描述</view>
						<rich-text class="detail-content" :nodes="detailData.description || '暂无描述'"></rich-text>
					</view>
				</template>
				<!-- REST API 文档 -->
				<template v-else>
					<view class="doc-card">
						<view class="doc-title">{{ detailData.apiName || '接口文档' }}</view>
						<view class="doc-info-item">
							<text class="doc-label">接口地址</text>
							<view class="copy-row">
								<text class="mono">{{ detailData.callUrl || '暂无' }}</text>
								<text class="copy-btn" @tap="copy(detailData.callUrl)">复制</text>
							</view>
						</view>
						<view class="doc-info-item">
							<text class="doc-label">请求方式</text>
							<text class="doc-value">{{ detailData.requestMethod || 'GET' }}</text>
						</view>
						<view class="doc-info-item">
							<text class="doc-label">返回类型</text>
							<text class="doc-value">{{ detailData.responseType || 'JSON' }}</text>
						</view>
					</view>

					<view class="table-section">
						<view class="section-title">请求Header：</view>
						<view class="table-container">
							<view class="table-header">
								<text class="col-name">名称</text>
								<text class="col-value">值</text>
							</view>
							<view v-for="(h, idx) in detailData.parsedHeaders" :key="idx" class="table-row">
								<text class="col-name">{{ h.name }}</text>
								<text class="col-value">{{ h.value }}</text>
							</view>
							<view v-if="!detailData.parsedHeaders?.length" class="empty-table">暂无数据</view>
						</view>
					</view>

					<view class="table-section">
						<view class="section-title">请求参数说明：</view>
						<view class="table-container">
							<view class="table-header">
								<text class="col-p-name">名称</text>
								<text class="col-p-req">必填</text>
								<text class="col-p-type">类型</text>
								<text class="col-p-desc">说明</text>
							</view>
							<view v-for="(p, idx) in detailData.parsedParams" :key="idx" class="table-row">
								<text class="col-p-name">{{ p.name }}</text>
								<text class="col-p-req">{{ p.required }}</text>
								<text class="col-p-type">{{ p.type }}</text>
								<text class="col-p-desc">{{ p.desc }}</text>
							</view>
							<view v-if="!detailData.parsedParams?.length" class="empty-table">暂无数据</view>
						</view>
					</view>

					<view class="detail-card">
						<view class="section-title">接口详细描述</view>
						<rich-text class="detail-content" :nodes="detailData.description || '暂无描述'"></rich-text>
					</view>
				</template>
			</view>
		</scroll-view>

		<!-- 评论弹窗 -->
		<uni-popup ref="commentPopup" type="dialog">
			<uni-popup-dialog
				mode="input"
				:title="replyingComment ? '回复评论' : '撰写评论'"
				:placeholder="replyingComment ? `回复 @${replyingComment.author}...` : '请输入您的评论...'"
				:before-close="true"
				@confirm="submitComment"
				@close="closeComment">
			</uni-popup-dialog>
		</uni-popup>
	</view>
</template>

<script setup>
	import { computed, ref, onMounted } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import apiMarketApi from '@/api/biz/api-market-api'
	import subscribeApi from '@/api/biz/subscribe-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const activeTab = ref('intro')
	const detailData = ref({})
	const comments = ref([])
	const apiId = ref('')
	const commentPopup = ref(null)
	const replyingComment = ref(null)
	const isSubscribed = ref(false)
	const subscribing = ref(false)
	const themeClass = computed(() => getThemeClass())

	onLoad((options) => {
		applyThemeChrome()
		apiId.value = options.id
		loadDetail()
		loadComments()
		loadSubscribeStatus()
	})

	const loadDetail = async () => {
		if (!apiId.value) return
		try {
			const data = await apiMarketApi.apiDetail({ apiId: apiId.value })
			if (data) {
				data.parsedTags = parseTags(data.tags)

				data.parsedHeaders = parseHeaders(data.requestHeaders)
				data.parsedParams = parseParams(data.requestParams)
				data.parsedScenarios = parseScenarios(data.scenarios)

				// 解析 MCP extInfo
				if (data.protocolType === 1 && data.extInfo) {
					try {
						const ext = typeof data.extInfo === 'string' ? JSON.parse(data.extInfo) : data.extInfo
						data.mcpServerUrl = ext.mcpServerUrl || ''
						data.mcpTools = Array.isArray(ext.mcpTools) ? ext.mcpTools : []
					} catch (e) {
						data.mcpServerUrl = ''
						data.mcpTools = []
					}
				}

				detailData.value = data
			}
		} catch (e) {
			console.error('加载详情失败', e)
		}
	}

	const loadComments = async () => {
		if (!apiId.value) return
		try {
			const res = await apiMarketApi.apiComment({ apiId: apiId.value })
			// request.js 默认返回 res.data.data
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			
			const map = {}
			const allComments = rawList.map(item => {
				const comment = {
					id: item.commentId,
					userId: item.userId || '',
					author: item.nickname || item.userId || '匿名用户',
					initial: (item.nickname || item.userId || 'A')[0],
					avatarUrl: item.avatar || '',
					date: item.createTime || '刚刚',
					content: item.content,
					likes: item.likeCount || 0,
					liked: item.isLiked || false,
					parentId: item.parentId,
					replies: [],
					replyTo: ''
				}
				map[comment.id] = comment
				return comment
			})

			const roots = []
			const findRootParent = (comment) => {
				if (!comment.parentId || !map[comment.parentId]) {
					return comment
				}
				return findRootParent(map[comment.parentId])
			}

			allComments.forEach(comment => {
				if (comment.parentId && map[comment.parentId]) {
					const directParent = map[comment.parentId]
					comment.replyTo = directParent.author
					const rootParent = findRootParent(comment)
					rootParent.replies.push(comment)
				} else {
					roots.push(comment)
				}
			})

			roots.sort((a, b) => new Date(b.date) - new Date(a.date))
			roots.forEach(root => {
				if (root.replies.length > 0) {
					root.replies.sort((a, b) => new Date(a.date) - new Date(b.date))
				}
			})

			comments.value = roots
		} catch (e) {
			console.error('加载评论失败', e)
		}
	}

	const resolveSubscribed = (data) => {
		if (typeof data === 'boolean') return data
		if (typeof data === 'number') return data === 1
		if (typeof data === 'string') return data === '1' || data === 'true'
		return Boolean(data?.subscribed || data?.isSubscribed || data?.status === 1)
	}

	const loadSubscribeStatus = async () => {
		if (!apiId.value) return
		try {
			const data = await subscribeApi.status({ apiId: apiId.value })
			isSubscribed.value = resolveSubscribed(data)
		} catch (e) {
			console.error('加载订阅状态失败', e)
		}
	}

	const toggleSubscribe = async () => {
		if (!apiId.value || subscribing.value) return
		const nextStatus = !isSubscribed.value
		subscribing.value = true
		try {
			if (nextStatus) {
				await subscribeApi.subscribe({ apiId: apiId.value })
				uni.$snowy.modal.msg('订阅成功')
			} else {
				await subscribeApi.cancel({ apiId: apiId.value })
				uni.$snowy.modal.msg('已取消订阅')
			}
			isSubscribed.value = nextStatus
		} catch (e) {
			console.error('更新订阅状态失败', e)
			uni.$snowy.modal.msg(nextStatus ? '订阅失败，请稍后重试' : '取消订阅失败，请稍后重试')
		} finally {
			subscribing.value = false
		}
	}

	const openComment = () => {
		replyingComment.value = null
		commentPopup.value.open()
	}

	const openReply = (comment) => {
		replyingComment.value = comment
		commentPopup.value.open()
	}

	const openUserHome = (userId) => {
		if (!userId) return
		uni.navigateTo({
			url: `/pages/user/home?userId=${encodeURIComponent(userId)}`
		})
	}

	const closeComment = () => {
		replyingComment.value = null
		commentPopup.value.close()
	}

	const submitComment = async (content) => {
		const value = typeof content === 'string' ? content.trim() : ''
		if (!value) {
			uni.$snowy.modal.msg('请输入评论内容')
			return
		}

		try {
			await apiMarketApi.apiCommentAdd({
				apiId: apiId.value,
				content: value,
				parentId: replyingComment.value ? replyingComment.value.id : ''
			})
			uni.$snowy.modal.msg('评论提交成功')
			replyingComment.value = null
			commentPopup.value.close()
			loadComments()
		} catch (e) {
			console.error('提交评论失败', e)
		}
	}

	const toggleLike = async (item) => {
		const originalLiked = item.liked
		const originalLikes = item.likes

		if (item.liked) {
			item.likes--
			item.liked = false
		} else {
			item.likes++
			item.liked = true
		}

		try {
			await apiMarketApi.apiCommentLike({ commentId: item.id })
		} catch (e) {
			item.liked = originalLiked
			item.likes = originalLikes
			console.error('点赞评论失败', e)
		}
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

	const parseHeaders = (headers) => {
		if (!headers) return []

		let headersList = []
		if (typeof headers === 'string') {
			try {
				const parsed = JSON.parse(headers)
				headersList = Array.isArray(parsed)
					? parsed
					: Object.keys(parsed).map(k => ({ name: k, value: parsed[k] }))
			} catch (e) {
				console.warn('Headers parse error:', e)
			}
		} else if (Array.isArray(headers)) {
			headersList = headers
		} else if (typeof headers === 'object') {
			headersList = Object.keys(headers).map(k => ({ name: k, value: headers[k] }))
		}

		return headersList.map(h => ({
			name: h.name || h.key || h.headerName || '',
			value: h.value || h.headerValue || ''
		}))
	}

	const parseParams = (params) => {
		if (!params) return []

		let paramsArr = []
		if (typeof params === 'string') {
			try {
				paramsArr = JSON.parse(params)
			} catch (e) {
				console.warn('Params parse error:', e)
			}
		} else if (Array.isArray(params)) {
			paramsArr = params
		}

		return Array.isArray(paramsArr) ? paramsArr.map(p => ({
			...p,
			name: p.name || p.fieldName || p.paramName || p.key || '',
			type: p.type || p.dataType || p.paramType || '',
			desc: p.desc || p.description || p.info || p.remark || '',
			required: (
				p.required === true || p.required === 'true' || p.required === '1' || p.required === '是' ||
				p.isMust === true || p.isMust === 'true' || p.isMust === '1' || p.isMust === '是'
			) ? '是' : '否'
		})) : []
	}

	const parseScenarios = (scenarios) => {
		if (!scenarios) return []

		let scenariosArr = []
		if (typeof scenarios === 'string') {
			try {
				scenariosArr = JSON.parse(scenarios)
			} catch (e) {
				console.warn('Scenarios parse error:', e)
			}
		} else if (Array.isArray(scenarios)) {
			scenariosArr = scenarios
		}

		return Array.isArray(scenariosArr) ? scenariosArr.map(s => ({
			title: s.title || s.name || '',
			desc: s.desc || s.description || ''
		})) : []
	}

	const copy = (text) => {
		if (!text) return
		uni.setClipboardData({
			data: text,
			success: () => {
				uni.$snowy.modal.msg('接口地址已复制')
			}
		})
	}
</script>

<style lang="scss" scoped>
	.detail-page {
		min-height: 100vh;
		background:
			radial-gradient(circle at 92% 0%, rgba(96, 165, 250, 0.22), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 46%, #ffffff 100%);
	}

	.detail-header {
		margin: 20rpx 24rpx 0;
		padding: 18rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		position: sticky;
		top: 0;
		z-index: 10;
		border-radius: 30rpx;
		background-color: rgba(255, 255, 255, 0.95);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.tab-container {
		display: flex;
		gap: 14rpx;
	}

	.tab-item {
		padding: 16rpx 22rpx;
		border-radius: 999rpx;
		font-size: 27rpx;
		color: #64748b;

		&.active {
			color: #2563eb;
			font-weight: bold;
			background: #eff6ff;
		}
	}

	.apply-btn {
		font-size: 25rpx;
		padding: 0 26rpx;
		height: 66rpx;
		line-height: 66rpx;
		margin: 0;
		border-radius: 999rpx;
		color: #ffffff;
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
		box-shadow: 0 12rpx 26rpx rgba(37, 99, 235, 0.22);
	}

	.apply-btn.subscribed {
		background: linear-gradient(135deg, #0f172a, #334155);
		box-shadow: none;
		color: #ffffff;
	}

	.content-scroll {
		height: calc(100vh - 126rpx);
	}

	.api-overview {
		background:
			radial-gradient(circle at top right, rgba(37, 99, 235, 0.16), transparent 36%),
			linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(239, 246, 255, 0.92));
		border: 1rpx solid rgba(191, 219, 254, 0.8);
		border-radius: 34rpx;
		padding: 30rpx;
		margin-bottom: 24rpx;
		display: flex;
		gap: 24rpx;
		align-items: center;
		box-shadow: 0 18rpx 42rpx rgba(15, 23, 42, 0.1);
	}

	.api-large-image {
		width: 180rpx;
		height: 136rpx;
		border-radius: 24rpx;
		flex-shrink: 0;
		background: #dbeafe;
	}

	.api-main-info {
		flex: 1;
		min-width: 0;
	}

	.api-title {
		font-size: 38rpx;
		font-weight: bold;
		color: #111827;
		margin-bottom: 16rpx;
		display: block;
	}

	.intro-section, .doc-section {
		padding: 24rpx;
	}

	.feature-card, .doc-card, .table-section, .detail-card, .comment-section {
		background-color: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		border-radius: 30rpx;
		padding: 30rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
	}

	.feature-item, .doc-info-item {
		display: flex;
		flex-direction: column;
		margin-bottom: 24rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.feature-label, .doc-label {
		font-size: 27rpx;
		font-weight: bold;
		color: #0f172a;
		margin-bottom: 10rpx;
	}

	.feature-value, .doc-value {
		font-size: 26rpx;
		color: #64748b;
		line-height: 1.6;
	}

	.tags-row {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}

	.detail-tag {
		margin-right: 8rpx;
	}

	.section-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #0f172a;
		margin-bottom: 20rpx;
	}

	.scene-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.scene-card {
		background-color: #f8fafc;
		border: 1rpx solid rgba(226, 232, 240, 0.9);
		border-radius: 24rpx;
		padding: 24rpx;
	}

	.scene-card-title {
		font-size: 28rpx;
		font-weight: bold;
		margin-bottom: 12rpx;
	}

	.scene-card-desc {
		font-size: 24rpx;
		color: #606266;
		line-height: 1.6;
	}

	.comment-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;
	}

	.comment-btn {
		font-size: 24rpx;
		padding: 0 20rpx;
		height: 56rpx;
		line-height: 56rpx;
		margin: 0;
		border-radius: 999rpx;
		color: #ffffff;
		background: #10b981;
	}

	.comment-item {
		display: flex;
		gap: 20rpx;
		padding: 24rpx 0;
		border-bottom: 1rpx solid #f0f2f5;

		&:last-child {
			border-bottom: none;
		}
	}

	.comment-avatar {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.comment-body {
		flex: 1;
	}

	.replies-list {
		margin-top: 20rpx;
		background-color: #f7f9fc;
		border-radius: 8rpx;
		padding: 16rpx;
	}

	.reply-item {
		margin-bottom: 16rpx;
		border-bottom: 1rpx solid #f0f2f5;
		padding-bottom: 12rpx;

		&:last-child {
			margin-bottom: 0;
			border-bottom: none;
			padding-bottom: 0;
		}
	}

	.reply-header {
		display: flex;
		justify-content: space-between;
		margin-bottom: 8rpx;
	}

	.reply-author {
		font-size: 24rpx;
		font-weight: bold;
		color: #303133;
	}

	.reply-date {
		font-size: 20rpx;
		color: #909399;
	}

	.reply-content {
		font-size: 24rpx;
		color: #606266;
		line-height: 1.5;
	}

	.comment-meta {
		display: flex;
		justify-content: space-between;
		margin-bottom: 10rpx;
	}

	.comment-author {
		font-size: 26rpx;
		font-weight: bold;
		color: #303133;
	}

	.comment-date {
		font-size: 22rpx;
		color: #909399;
	}

	.comment-content {
		font-size: 26rpx;
		color: #303133;
		line-height: 1.6;
		margin-bottom: 12rpx;
	}

	.like-row {
		display: flex;
		align-items: center;
		gap: 8rpx;
		font-size: 24rpx;
		color: #999;
	}

	.comment-actions {
		display: flex;
		align-items: center;
		gap: 22rpx;
		margin-top: 12rpx;
	}

	.comment-actions.compact {
		margin-top: 10rpx;
	}

	.reply-btn {
		font-size: 24rpx;
		color: #64748b;
	}

	.like-text.active {
		color: #2563eb;
	}

	.reply-target {
		margin-left: 8rpx;
		color: #2563eb;
		font-weight: 400;
	}

	.doc-title {
		font-size: 32rpx;
		font-weight: bold;
		margin-bottom: 30rpx;
	}

	.copy-row {
		display: flex;
		align-items: center;
		gap: 20rpx;
		background-color: #f8fafc;
		padding: 16rpx;
		border-radius: 18rpx;
	}

	.mono {
		flex: 1;
		font-size: 24rpx;
		color: #606266;
		word-break: break-all;
	}

	.copy-btn {
		font-size: 24rpx;
		color: #2563eb;
		flex-shrink: 0;
	}

	.table-container {
		border: 1rpx solid #f0f2f5;
		border-radius: 8rpx;
		overflow: hidden;
	}

	.table-header {
		display: flex;
		background-color: #f7f9fc;
		padding: 16rpx;
		font-size: 24rpx;
		font-weight: bold;
		color: #303133;
	}

	.table-row {
		display: flex;
		padding: 16rpx;
		font-size: 24rpx;
		color: #606266;
		border-top: 1rpx solid #f0f2f5;
	}

	.protocol-tag-row {
		display: flex;
		align-items: center;
	}

	.mcp-tag {
		display: inline-block;
		padding: 6rpx 18rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 700;
		color: #ffffff;
		background: linear-gradient(135deg, #059669, #10b981);
		box-shadow: 0 4rpx 12rpx rgba(5, 150, 105, 0.25);
	}

	.rest-tag {
		display: inline-block;
		padding: 6rpx 18rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 700;
		color: #ffffff;
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
		box-shadow: 0 4rpx 12rpx rgba(37, 99, 235, 0.25);
	}

	.mcp-schema {
		margin-top: 12rpx;
		padding: 16rpx;
		background: #1e293b;
		color: #e2e8f0;
		border-radius: 16rpx;
		font-size: 22rpx;
		overflow-x: auto;
		white-space: pre-wrap;
	}

	.col-name { width: 40%; }
	.col-value { width: 60%; }

	.col-p-name { width: 25%; }
	.col-p-req { width: 15%; }
	.col-p-type { width: 20%; }
	.col-p-desc { width: 40%; }

	.empty-table {
		padding: 30rpx;
		text-align: center;
		font-size: 24rpx;
		color: #909399;
	}

	.detail-content {
		font-size: 26rpx;
		color: #606266;
		line-height: 1.8;
	}
</style>
