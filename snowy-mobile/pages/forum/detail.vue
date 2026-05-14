<template>
	<view class="detail-page" :class="themeClass">
		<view v-if="loading" class="state-card">
			<view class="loading-dot"></view>
			<text>正在加载帖子详情...</text>
		</view>

		<view v-else-if="loadError" class="state-card">
			<uni-icons type="info-filled" size="34" color="#ef4444"></uni-icons>
			<text>{{ loadError }}</text>
			<button class="retry-btn snowy-btn-primary" size="mini" @tap="refreshDetail">重新加载</button>
		</view>

		<view v-else class="post-detail">
			<view class="post-header">
				<view class="post-author" @tap="openUserHome(post.userId)">
					<image :src="post.avatar" class="author-avatar" mode="aspectFill"></image>
					<view class="author-info">
						<text class="author-name">{{ post.author }}</text>
						<view class="author-extra">
							<text>{{ post.date }}</text>
							<text class="dot">·</text>
							<text>{{ post.views }} 浏览</text>
						</view>
					</view>
				</view>
				<view class="more-btn" @tap="showMoreActions">
					<uni-icons type="more-filled" size="20" color="#64748b"></uni-icons>
				</view>
			</view>

			<view class="post-title">{{ post.title || '未命名帖子' }}</view>
			<view v-if="post.intro" class="post-intro">{{ post.intro }}</view>

			<view class="post-content">
				<rich-text :nodes="post.content"></rich-text>
			</view>

			<view class="link-preview" v-if="post.previewImage" @tap="previewPostImage">
				<image :src="post.previewImage" mode="widthFix" class="preview-image"></image>
				<view class="image-mask">
					<uni-icons type="eye" size="16" color="#ffffff"></uni-icons>
					<text>点击预览图片</text>
				</view>
			</view>

			<view class="post-actions">
				<view class="action" :class="{ active: isLiked }" @tap="onLike">
					<uni-icons :type="isLiked ? 'hand-up-filled' : 'hand-up'" size="18" :color="isLiked ? '#2563eb' : '#475569'"></uni-icons>
					<text>{{ isLiked ? '已点赞' : '点赞' }} {{ post.likes }}</text>
				</view>
				<view class="action" @tap="scrollToComments">
					<uni-icons type="chat" size="18" color="#475569"></uni-icons>
					<text>评论 {{ post.comments }}</text>
				</view>
				<view class="action" @tap="onShare">
					<uni-icons type="redo" size="18" color="#475569"></uni-icons>
					<text>分享</text>
				</view>
			</view>

			<view class="comment-box" id="comment-section">
				<view class="comment-head">
					<view>
						<view class="comment-title">评论区</view>
						<view class="comment-subtitle">{{ comments.length }} 条主评论，{{ totalCommentCount }} 条讨论</view>
					</view>
					<text class="refresh-comments" @tap="getComments(postId)">刷新</text>
				</view>

				<view class="comment-input-area">
					<view v-if="replyTarget" class="reply-indicator">
						<text>正在回复 @{{ replyTarget.author }}</text>
						<text class="cancel-reply" @tap="cancelReply">取消</text>
					</view>
					<textarea
						v-model="commentText"
						class="comment-textarea"
						:placeholder="replyTarget ? `回复 ${replyTarget.author}...` : '写下你的评论...'"
						auto-height
						maxlength="500"></textarea>
					<view class="comment-submit-row">
						<text class="count-tip">{{ commentText.length }}/500</text>
						<view class="submit-actions">
							<button class="clear-btn snowy-btn-grey" size="mini" @tap="resetComment">清空</button>
							<button class="submit-btn snowy-btn-primary" size="mini" :loading="submitting" @tap="submitComment">发布</button>
						</view>
					</view>
				</view>

				<view v-if="commentsLoading" class="comment-state">评论加载中...</view>
				<view v-else-if="!comments.length" class="comment-empty">
					<uni-icons type="chat" size="36" color="#94a3b8"></uni-icons>
					<text>还没有评论，来发布第一条讨论吧</text>
				</view>

				<view v-else class="comment-list">
					<view class="comment-item-wrapper" v-for="c in comments" :key="c.id">
						<view class="comment-item">
							<image :src="c.avatar" class="comment-avatar" mode="aspectFill" @tap="openUserHome(c.userId)"></image>
							<view class="comment-main">
								<view class="comment-meta">
									<text class="c-author">{{ c.author }}</text>
									<text class="c-date">{{ c.date }}</text>
								</view>
								<view class="c-text">{{ c.text }}</view>
								<view class="c-actions">
									<text class="reply-btn" @tap="replyToComment(c)">回复</text>
									<text class="comment-like-btn" :class="{ active: c.isLiked }" @tap="likeComment(c)">
										{{ c.isLiked ? '已赞' : '点赞' }} {{ c.likeCount || '' }}
									</text>
									<text class="copy-btn" @tap="copyText(c.text)">复制</text>
								</view>
							</view>
						</view>

						<view class="sub-comments" v-if="c.children && c.children.length > 0">
							<view class="sub-comment-item" v-for="sub in (c.isExpanded ? c.children : c.children.slice(0, 2))" :key="sub.id">
								<image :src="sub.avatar" class="sub-comment-avatar" mode="aspectFill" @tap="openUserHome(sub.userId)"></image>
								<view class="comment-main">
									<view class="comment-meta">
										<view class="c-author">
											{{ sub.author }}
											<text v-if="sub.replyTo" class="reply-to">回复 {{ sub.replyTo }}</text>
										</view>
										<text class="c-date">{{ sub.date }}</text>
									</view>
									<view class="c-text">{{ sub.text }}</view>
									<view class="c-actions">
										<text class="reply-btn" @tap="replyToComment(sub)">回复</text>
										<text class="comment-like-btn" :class="{ active: sub.isLiked }" @tap="likeComment(sub)">
											{{ sub.isLiked ? '已赞' : '点赞' }} {{ sub.likeCount || '' }}
										</text>
										<text class="copy-btn" @tap="copyText(sub.text)">复制</text>
									</view>
								</view>
							</view>

							<view v-if="c.children.length > 2" class="expand-btn" @tap="c.isExpanded = !c.isExpanded">
								{{ c.isExpanded ? '收起回复' : `展开剩余 ${c.children.length - 2} 条回复` }}
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onLoad, onPullDownRefresh, onShareAppMessage } from '@dcloudio/uni-app'
	import forumApi from '@/api/biz/forum-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const fallbackAvatar = 'https://via.placeholder.com/80x80.png?text=User'
	const post = ref({
		title: '',
		intro: '',
		author: '',
		avatar: fallbackAvatar,
		userId: '',
		date: '',
		content: '',
		previewImage: '',
		likes: 0,
		comments: 0,
		shares: 0,
		views: 0
	})

	const comments = ref([])
	const isLiked = ref(false)
	const likeSubmitting = ref(false)
	const commentText = ref('')
	const postId = ref('')
	const replyTarget = ref(null)
	const loading = ref(true)
	const commentsLoading = ref(false)
	const submitting = ref(false)
	const loadError = ref('')
	const themeClass = computed(() => getThemeClass())

	const totalCommentCount = computed(() => {
		return comments.value.reduce((total, item) => total + 1 + (item.children?.length || 0), 0)
	})

	onLoad((options) => {
		applyThemeChrome()
		postId.value = options.id || ''
		refreshDetail()
	})

	onPullDownRefresh(async () => {
		await refreshDetail()
		uni.stopPullDownRefresh()
	})

	onShareAppMessage(() => {
		return {
			title: post.value.title || '论坛帖子',
			path: `/pages/forum/detail?id=${postId.value}`,
			imageUrl: post.value.previewImage || ''
		}
	})

	const normalizeAvatar = (avatar, size = 80) => {
		const value = (avatar || '').replace(/`/g, '').trim()
		return value || `https://via.placeholder.com/${size}x${size}.png?text=User`
	}

	const escapeHtml = (value) => {
		return value
			.replace(/&/g, '&amp;')
			.replace(/</g, '&lt;')
			.replace(/>/g, '&gt;')
	}

	const normalizeTextToHtml = (value) => {
		if (!value) return '<p>暂无内容</p>'
		if (/<[a-z][\s\S]*>/i.test(value)) return value
		return value
			.split(/\n{2,}/)
			.map(block => `<p>${escapeHtml(block).replace(/\n/g, '<br/>')}</p>`)
			.join('')
	}

	const refreshDetail = async () => {
		if (!postId.value) {
			loading.value = false
			loadError.value = '帖子参数缺失，请返回后重试'
			return
		}
		loading.value = true
		loadError.value = ''
		try {
			await getDetail()
			if (loadError.value) return
			await getComments(postId.value)
		} catch (error) {
			console.error('刷新帖子详情失败:', error)
			loadError.value = '帖子加载失败，请稍后重试'
		} finally {
			loading.value = false
		}
	}

	const getDetail = async () => {
		const data = await forumApi.forumDetail({ postId: postId.value })
		if (!data) {
			loadError.value = '帖子不存在或已被移除'
			return
		}
		post.value = {
			title: data.title || '',
			intro: data.postIntro || '',
			author: data.nickname || data.username || '匿名用户',
			avatar: normalizeAvatar(data.avatar, 80),
			userId: data.userId || '',
			date: data.createTime || '刚刚',
			content: normalizeTextToHtml(data.content || ''),
			previewImage: data.postImg || '',
			likes: data.likeCount || 0,
			comments: data.commentCount || 0,
			shares: data.shareCount || 0,
			views: data.viewCount || 0
		}
		isLiked.value = Boolean(data.isLiked)
		uni.setNavigationBarTitle({
			title: post.value.title || '帖子详情'
		})
	}

	const getComments = async (id) => {
		if (!id) return
		commentsLoading.value = true
		try {
			const res = await forumApi.forumCommentList({ postId: id })
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			const commentMap = new Map()
			const allComments = []

			rawList.forEach(item => {
				const formattedItem = {
					id: item.commentId,
					parentId: item.parentId,
					userId: item.userId || '',
					author: item.nickname || '匿名用户',
					avatar: normalizeAvatar(item.avatar, 40),
					date: item.createTime || '',
					text: item.content || '',
					likeCount: item.likeCount || 0,
					isLiked: Boolean(item.isLiked),
					replyTo: '',
					children: [],
					isExpanded: false
				}

				commentMap.set(item.commentId, formattedItem)
				allComments.push(formattedItem)
			})

			const findRootParent = (comment) => {
				let current = comment
				while (current.parentId && commentMap.has(current.parentId)) {
					const parent = commentMap.get(current.parentId)
					if (!parent.parentId || !commentMap.has(parent.parentId)) {
						return parent
					}
					current = parent
				}
				return comment
			}

			const rootComments = []
			allComments.forEach(item => {
				if (item.parentId && commentMap.has(item.parentId)) {
					const parent = commentMap.get(item.parentId)
					const rootParent = findRootParent(item)
					item.replyTo = parent.author
					if (rootParent.id !== item.id) {
						rootParent.children.push(item)
					}
				} else {
					rootComments.push(item)
				}
			})

			rootComments.sort((a, b) => new Date(b.date) - new Date(a.date))
			rootComments.forEach(root => {
				root.children.sort((a, b) => new Date(a.date) - new Date(b.date))
			})

			comments.value = rootComments
		} catch (error) {
			console.error('获取评论列表失败:', error)
			uni.$snowy.modal.msg('评论加载失败')
		} finally {
			commentsLoading.value = false
		}
	}

	const onLike = async () => {
		if (!postId.value || likeSubmitting.value) return
		const originalLiked = isLiked.value
		const originalLikes = post.value.likes
		isLiked.value = !originalLiked
		post.value.likes = originalLiked ? Math.max(0, post.value.likes - 1) : post.value.likes + 1
		likeSubmitting.value = true
		try {
			await forumApi.forumPostLike({ postId: postId.value })
			uni.$snowy.modal.msg(isLiked.value ? '点赞成功' : '已取消点赞')
		} catch (error) {
			isLiked.value = originalLiked
			post.value.likes = originalLikes
			console.error('帖子点赞失败:', error)
			uni.$snowy.modal.msg('操作失败，请稍后重试')
		} finally {
			likeSubmitting.value = false
		}
	}

	const likeComment = async (comment) => {
		if (!comment?.id || comment.likeSubmitting) return
		const originalLiked = comment.isLiked
		const originalCount = comment.likeCount || 0
		comment.isLiked = !originalLiked
		comment.likeCount = originalLiked ? Math.max(0, originalCount - 1) : originalCount + 1
		comment.likeSubmitting = true
		try {
			await forumApi.forumCommentLike({ commentId: comment.id })
		} catch (error) {
			comment.isLiked = originalLiked
			comment.likeCount = originalCount
			console.error('评论点赞失败:', error)
			uni.$snowy.modal.msg('评论点赞失败，请稍后重试')
		} finally {
			comment.likeSubmitting = false
		}
	}

	const buildShareText = () => {
		return `${post.value.title || '论坛帖子'}\n${post.value.intro || post.value.author || ''}\n/pages/forum/detail?id=${postId.value}`
	}

	const onShare = () => {
		uni.setClipboardData({
			data: buildShareText(),
			success: () => {
				uni.$snowy.modal.msg('分享内容已复制')
			}
		})
	}

	const copyText = (text) => {
		if (!text) {
			uni.$snowy.modal.msg('暂无可复制内容')
			return
		}
		uni.setClipboardData({
			data: text,
			success: () => {
				uni.$snowy.modal.msg('已复制')
			}
		})
	}

	const previewPostImage = () => {
		if (!post.value.previewImage) return
		uni.previewImage({
			urls: [post.value.previewImage],
			current: post.value.previewImage
		})
	}

	const scrollToComments = () => {
		uni.pageScrollTo({
			selector: '#comment-section',
			duration: 300
		})
	}

	const submitComment = async () => {
		const content = commentText.value.trim()
		if (!content) {
			uni.$snowy.modal.msg('请输入评论内容')
			return
		}
		if (!postId.value) {
			uni.$snowy.modal.msg('帖子信息异常，请返回重试')
			return
		}
		if (submitting.value) return

		submitting.value = true
		try {
			await forumApi.forumCommentAdd({
				postId: postId.value,
				content,
				parentId: replyTarget.value ? replyTarget.value.id : ''
			})
			resetComment()
			post.value.comments += 1
			await getComments(postId.value)
			uni.$snowy.modal.msg('发布成功')
		} catch (error) {
			console.error('提交评论失败:', error)
			uni.$snowy.modal.msg('发布失败，请稍后重试')
		} finally {
			submitting.value = false
		}
	}

	const resetComment = () => {
		commentText.value = ''
		replyTarget.value = null
	}

	const cancelReply = () => {
		resetComment()
	}

	const replyToComment = (comment) => {
		replyTarget.value = comment
		commentText.value = ''
		scrollToComments()
	}

	const openUserHome = (userId) => {
		if (!userId) return
		uni.navigateTo({
			url: `/pages/user/home?userId=${encodeURIComponent(userId)}`
		})
	}

	const showMoreActions = () => {
		uni.showActionSheet({
			itemList: ['复制帖子链接', '复制正文内容', '举报内容', '隐藏此内容'],
			success: (res) => {
				if (res.tapIndex === 0) {
					onShare()
					return
				}
				if (res.tapIndex === 1) {
					copyText(`${post.value.title}\n${post.value.intro}\n${post.value.content.replace(/<[^>]+>/g, '')}`)
					return
				}
				if (res.tapIndex === 2) {
					uni.$snowy.modal.msg('举报已收到，我们会尽快处理')
					return
				}
				if (res.tapIndex === 3) {
					uni.$snowy.modal.confirm('确定隐藏此内容并返回列表吗？').then(() => {
						uni.navigateBack()
					})
				}
			}
		})
	}
</script>

<style lang="scss" scoped>
	.detail-page {
		min-height: 100vh;
		padding: 24rpx;
		background:
			radial-gradient(circle at 92% 0%, rgba(37, 99, 235, 0.18), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.state-card,
	.post-detail {
		border: 1rpx solid rgba(226, 232, 240, 0.94);
		border-radius: 34rpx;
		background: rgba(255, 255, 255, 0.97);
		box-shadow: 0 20rpx 48rpx rgba(15, 23, 42, 0.1);
	}

	.state-card {
		min-height: 420rpx;
		padding: 44rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 22rpx;
		color: #64748b;
		font-size: 28rpx;
		text-align: center;
	}

	.loading-dot {
		width: 56rpx;
		height: 56rpx;
		border-radius: 50%;
		border: 6rpx solid #dbeafe;
		border-top-color: #2563eb;
		animation: spin 0.9s linear infinite;
	}

	@keyframes spin {
		to {
			transform: rotate(360deg);
		}
	}

	.retry-btn {
		margin-top: 8rpx;
	}

	.post-detail {
		padding: 30rpx;
	}

	.post-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 26rpx;
	}

	.post-author {
		display: flex;
		align-items: center;
		gap: 20rpx;
		min-width: 0;
	}

	.author-avatar {
		width: 82rpx;
		height: 82rpx;
		border-radius: 28rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.author-info {
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.author-name {
		font-weight: 800;
		font-size: 30rpx;
		color: #0f172a;
	}

	.author-extra {
		display: flex;
		align-items: center;
		gap: 8rpx;
		font-size: 23rpx;
		color: #94a3b8;
	}

	.dot {
		color: #cbd5e1;
	}

	.more-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 22rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
		flex-shrink: 0;
	}

	.post-title {
		font-size: 42rpx;
		line-height: 1.28;
		font-weight: 900;
		color: #0f172a;
	}

	.post-intro {
		margin-top: 18rpx;
		padding: 20rpx 22rpx;
		border-radius: 24rpx;
		background: #eff6ff;
		color: #2563eb;
		font-size: 26rpx;
		line-height: 1.7;
	}

	.post-content {
		margin-top: 28rpx;
		padding: 26rpx;
		border-radius: 28rpx;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
		color: #334155;
		line-height: 1.8;
		font-size: 29rpx;
		word-break: break-word;
	}

	.link-preview {
		position: relative;
		margin-top: 26rpx;
		border-radius: 28rpx;
		overflow: hidden;
		border: 1rpx solid #e2e8f0;
		background: #dbeafe;
	}

	.preview-image {
		width: 100%;
		display: block;
	}

	.image-mask {
		position: absolute;
		left: 18rpx;
		bottom: 18rpx;
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 10rpx 16rpx;
		border-radius: 999rpx;
		background: rgba(15, 23, 42, 0.68);
		color: #ffffff;
		font-size: 22rpx;
	}

	.post-actions {
		display: flex;
		gap: 16rpx;
		margin-top: 28rpx;
		padding: 20rpx 0 4rpx;
		border-top: 1rpx solid #e2e8f0;
	}

	.action {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		height: 72rpx;
		border-radius: 999rpx;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
		color: #475569;
		font-size: 25rpx;
		font-weight: 700;
	}

	.action.active {
		background: #dbeafe;
		border-color: #bfdbfe;
		color: #2563eb;
	}

	.comment-box {
		margin-top: 34rpx;
	}

	.comment-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
	}

	.comment-title {
		font-size: 32rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.comment-subtitle {
		margin-top: 6rpx;
		font-size: 23rpx;
		color: #94a3b8;
	}

	.refresh-comments {
		font-size: 24rpx;
		color: #2563eb;
		font-weight: 700;
	}

	.comment-input-area {
		background-color: #f8fafc;
		border: 1rpx solid #e2e8f0;
		border-radius: 26rpx;
		padding: 22rpx;
		margin-bottom: 30rpx;
	}

	.reply-indicator {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 16rpx;
		padding: 14rpx 18rpx;
		border-radius: 16rpx;
		background: #eff6ff;
		color: #2563eb;
		font-size: 24rpx;
	}

	.cancel-reply {
		color: #ef4444;
		font-weight: 700;
	}

	.comment-textarea {
		width: 100%;
		font-size: 28rpx;
		color: #334155;
		min-height: 120rpx;
		line-height: 1.7;
	}

	.comment-submit-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		margin-top: 18rpx;
	}

	.count-tip {
		font-size: 22rpx;
		color: #94a3b8;
	}

	.submit-actions {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.comment-state,
	.comment-empty {
		padding: 44rpx 20rpx;
		border-radius: 24rpx;
		background: #f8fafc;
		color: #94a3b8;
		font-size: 26rpx;
		text-align: center;
	}

	.comment-empty {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 14rpx;
	}

	.comment-list {
		margin-top: 20rpx;
	}

	.comment-item-wrapper {
		margin-bottom: 18rpx;
	}

	.comment-item {
		display: flex;
		gap: 18rpx;
		padding: 22rpx;
		border-radius: 24rpx;
		background: #ffffff;
		border: 1rpx solid #e2e8f0;
	}

	.comment-avatar {
		width: 62rpx;
		height: 62rpx;
		border-radius: 22rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.comment-main {
		flex: 1;
		min-width: 0;
	}

	.comment-meta {
		display: flex;
		justify-content: space-between;
		gap: 14rpx;
		margin-bottom: 10rpx;
	}

	.c-author {
		font-size: 26rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.c-date {
		font-size: 22rpx;
		color: #94a3b8;
		flex-shrink: 0;
	}

	.c-text {
		font-size: 26rpx;
		color: #334155;
		line-height: 1.65;
		margin-bottom: 12rpx;
		white-space: pre-wrap;
		word-break: break-word;
	}

	.c-actions {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.reply-btn,
	.comment-like-btn,
	.copy-btn {
		font-size: 24rpx;
		font-weight: 700;
		color: #2563eb;
	}

	.comment-like-btn {
		color: #64748b;
	}

	.comment-like-btn.active {
		color: #2563eb;
	}

	.copy-btn {
		color: #64748b;
	}

	.sub-comments {
		margin-left: 78rpx;
		margin-top: 12rpx;
		background-color: #f8fafc;
		border: 1rpx solid #e2e8f0;
		border-radius: 22rpx;
		padding: 18rpx;
	}

	.sub-comment-item {
		display: flex;
		gap: 16rpx;
		padding: 16rpx 0;
		border-bottom: 1rpx solid #e2e8f0;

		&:first-child {
			padding-top: 0;
		}

		&:last-child {
			border-bottom: none;
			padding-bottom: 0;
		}
	}

	.sub-comment-avatar {
		width: 48rpx;
		height: 48rpx;
		border-radius: 18rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.reply-to {
		color: #94a3b8;
		font-weight: 500;
		margin-left: 10rpx;
		font-size: 24rpx;
	}

	.expand-btn {
		margin-top: 16rpx;
		font-size: 24rpx;
		color: #2563eb;
		text-align: center;
		font-weight: 800;
	}
</style>
