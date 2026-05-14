<template>
	<view class="publish-page" :class="themeClass">
		<view class="form-card">
			<view class="section-title">发布论坛帖子</view>
			<view class="section-desc">把经验、问题或方案整理成帖子，提交到论坛里和大家交流。</view>

			<view class="field-block">
				<text class="field-label">帖子分类</text>
				<picker :range="categoryOptions" range-key="label" @change="handleCategoryChange">
					<view class="picker-field">
						<text :class="forumForm.categoryId ? 'field-value' : 'field-placeholder'">
							{{ selectedCategoryLabel || '请选择论坛分类' }}
						</text>
						<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
					</view>
				</picker>
			</view>

			<view class="field-block">
				<text class="field-label">帖子标题</text>
				<input v-model.trim="forumForm.title" class="text-field" maxlength="60" placeholder="写一个清晰明确的标题" />
			</view>

			<view class="field-block">
				<text class="field-label">帖子简介</text>
				<textarea v-model.trim="forumForm.postIntro" class="textarea-field short" maxlength="120" auto-height placeholder="用 1-2 句话概括帖子想讨论的问题或分享的重点"></textarea>
			</view>

			<view class="field-block">
				<text class="field-label">封面图片</text>
				<view class="cover-uploader" @tap="chooseCover">
					<image v-if="forumForm.postImg" :src="forumForm.postImg" mode="aspectFill" class="cover-preview"></image>
					<view v-else class="cover-placeholder">
						<uni-icons type="image" size="32" color="#94a3b8"></uni-icons>
						<text class="cover-hint">点击选择封面</text>
					</view>
				</view>
			</view>

			<view class="field-block">
				<text class="field-label">帖子内容</text>
				<textarea v-model.trim="forumForm.content" class="textarea-field content" maxlength="-1" auto-height placeholder="补充背景、问题、经验或解决方案，让帖子更有讨论价值"></textarea>
			</view>

			<view class="action-row">
				<button class="ghost-btn snowy-btn-grey" @tap="resetForumForm">清空内容</button>
				<button class="primary-btn snowy-btn-primary" :loading="submitting" @tap="handleForumPublish">发布帖子</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { computed, ref, onMounted } from 'vue'
	import forumApi from '@/api/biz/forum-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const createForumForm = () => ({
		categoryId: '',
		title: '',
		postImg: '',
		postIntro: '',
		content: ''
	})

	const forumForm = ref(createForumForm())
	const categoryOptions = ref([])
	const submitting = ref(false)
	const themeClass = computed(() => getThemeClass())

	const selectedCategoryLabel = computed(() => {
		return categoryOptions.value.find(item => item.value === forumForm.value.categoryId)?.label || ''
	})

	const loadCategoryOptions = async () => {
		try {
			const res = await forumApi.forumCategoryList()
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			categoryOptions.value = rawList
				.sort((a, b) => (a.sort || 0) - (b.sort || 0))
				.map(item => ({
					label: item.categoryName,
					value: item.categoryId
				}))
		} catch (error) {
			console.error('加载论坛分类失败:', error)
			uni.$snowy.modal.msg('论坛分类加载失败')
		}
	}

	const handleCategoryChange = (event) => {
		const index = Number(event.detail.value)
		const selected = categoryOptions.value[index]
		if (selected) {
			forumForm.value.categoryId = selected.value
		}
	}

	const resetForumForm = () => {
		forumForm.value = createForumForm()
	}

	const chooseCover = () => {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			success: (res) => {
				const tempPath = res.tempFilePaths[0]
				forumForm.value.postImg = tempPath
			}
		})
	}

	const handleForumPublish = async () => {
		if (!forumForm.value.categoryId) {
			uni.$snowy.modal.msg('请选择帖子分类')
			return
		}
		if (!forumForm.value.title) {
			uni.$snowy.modal.msg('请输入帖子标题')
			return
		}
		if (!forumForm.value.content) {
			uni.$snowy.modal.msg('请输入帖子内容')
			return
		}

		submitting.value = true
		try {
			await forumApi.forumCreateAndSubmit({
				categoryId: forumForm.value.categoryId,
				title: forumForm.value.title,
				postImg: forumForm.value.postImg,
				postIntro: forumForm.value.postIntro,
				content: forumForm.value.content
			})
			uni.$snowy.modal.msg('帖子已提交')
			resetForumForm()
			setTimeout(() => {
				uni.navigateBack()
			}, 400)
		} catch (error) {
			console.error('发布帖子失败:', error)
			uni.$snowy.modal.msg('发布失败，请稍后重试')
		} finally {
			submitting.value = false
		}
	}

	onMounted(() => {
		applyThemeChrome()
		loadCategoryOptions()
	})
</script>

<style lang="scss" scoped>
	.publish-page {
		min-height: 100vh;
		padding: 24rpx;
		background:
			radial-gradient(circle at 94% 0%, rgba(14, 165, 233, 0.2), transparent 30%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 50%, #ffffff 100%);
	}

	.form-card {
		padding: 28rpx;
		border-radius: 32rpx;
		background: rgba(255, 255, 255, 0.96);
		border: 1rpx solid rgba(226, 232, 240, 0.9);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, 0.1);
	}

	.section-title {
		font-size: 38rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.section-desc {
		margin-top: 12rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: #64748b;
	}

	.field-block {
		margin-top: 28rpx;
	}

	.field-label {
		display: block;
		margin-bottom: 14rpx;
		font-size: 26rpx;
		font-weight: 700;
		color: #334155;
	}

	.picker-field,
	.text-field,
	.textarea-field {
		width: 100%;
		box-sizing: border-box;
		border-radius: 24rpx;
		border: 1rpx solid #dbe4f0;
		background: #f8fafc;
		color: #0f172a;
	}

	.picker-field {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 24rpx;
		min-height: 92rpx;
	}

	.field-placeholder {
		color: #94a3b8;
		font-size: 28rpx;
	}

	.field-value {
		color: #0f172a;
		font-size: 28rpx;
	}

	.text-field {
		height: 92rpx;
		padding: 0 24rpx;
		font-size: 28rpx;
	}

	.textarea-field {
		padding: 24rpx;
		font-size: 28rpx;
		line-height: 1.7;
	}

	.textarea-field.short {
		min-height: 150rpx;
	}

	.textarea-field.content {
		min-height: 320rpx;
	}

	.preview-image {
		width: 100%;
		height: 320rpx;
		margin-top: 18rpx;
		border-radius: 24rpx;
		background: #dbeafe;
	}

	.action-row {
		display: flex;
		gap: 20rpx;
		margin-top: 34rpx;
	}

	.action-row button {
		flex: 1;
		border-radius: 999rpx;
	}
</style>
