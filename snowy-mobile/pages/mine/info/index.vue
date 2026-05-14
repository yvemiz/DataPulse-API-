<template>
	<view class="info-page">
		<view class="hero-card">
			<image v-if="profile.avatar" :src="profile.avatar" class="avatar" mode="aspectFill"></image>
			<view v-else class="avatar avatar-fallback">{{ avatarText }}</view>
			<view class="hero-copy">
				<view class="hero-name">{{ profile.nickname || profile.name || '未登录用户' }}</view>
				<view class="hero-desc">{{ profile.signature || '完善你的个人资料，让协作更高效' }}</view>
			</view>
		</view>

		<view class="info-card">
			<view v-for="item in profileRows" :key="item.label" class="info-row">
				<text class="info-label">{{ item.label }}</text>
				<text class="info-value">{{ item.value || '未填写' }}</text>
			</view>
		</view>

		<button class="edit-btn snowy-btn-primary" @tap="uni.navigateTo({ url: '/pages/mine/info/edit' })">编辑资料</button>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	import store from '@/store/index'
	import userCenterApi from '@/api/biz/user-center-api'

	const profile = ref({})

	const avatarText = computed(() => String(profile.value.nickname || profile.value.name || 'DP').slice(0, 2).toUpperCase())

	const genderText = (value) => {
		const options = uni.$snowy.tool.dictList('GENDER') || []
		const matched = options.find(item => String(item.value) === String(value))
		return matched?.text || value || ''
	}

	const profileRows = computed(() => [
		{ label: '账号', value: profile.value.account },
		{ label: '姓名', value: profile.value.name },
		{ label: '昵称', value: profile.value.nickname },
		{ label: '手机号', value: profile.value.phone },
		{ label: '邮箱', value: profile.value.email },
		{ label: '性别', value: genderText(profile.value.gender) },
		{ label: '毕业院校', value: profile.value.college },
		{ label: '学历', value: profile.value.education }
	])

	const loadProfile = async () => {
		try {
			const data = await userCenterApi.getUserProfile()
			profile.value = {
				...(store.getters.userInfo || {}),
				...(data || {}),
				avatar: (data?.avatar || store.getters.userInfo?.avatar || '').replace(/`/g, '').trim()
			}
		} catch (error) {
			console.error('获取个人资料失败:', error)
			profile.value = store.getters.userInfo || {}
			uni.$snowy.modal.msg('个人资料加载失败')
		}
	}

	onShow(() => {
		loadProfile()
	})
</script>

<style lang="scss" scoped>
	.info-page {
		min-height: 100vh;
		padding: 24rpx;
		background:
			radial-gradient(circle at 88% 0%, rgba(37, 99, 235, 0.18), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.hero-card,
	.info-card {
		border-radius: 34rpx;
		border: 1rpx solid rgba(226, 232, 240, 0.94);
		background: rgba(255, 255, 255, 0.97);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, 0.08);
	}

	.hero-card {
		padding: 32rpx;
		display: flex;
		align-items: center;
		gap: 22rpx;
	}

	.avatar {
		width: 118rpx;
		height: 118rpx;
		border-radius: 36rpx;
		background: #dbeafe;
		flex-shrink: 0;
	}

	.avatar-fallback {
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 36rpx;
		font-weight: 900;
		color: #2563eb;
	}

	.hero-copy {
		flex: 1;
		min-width: 0;
	}

	.hero-name {
		font-size: 38rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.hero-desc {
		margin-top: 10rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: #64748b;
	}

	.info-card {
		margin-top: 22rpx;
		padding: 8rpx 28rpx;
	}

	.info-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		padding: 24rpx 0;
		border-bottom: 1rpx solid #e2e8f0;
	}

	.info-row:last-child {
		border-bottom: none;
	}

	.info-label {
		font-size: 25rpx;
		color: #94a3b8;
	}

	.info-value {
		max-width: 58%;
		text-align: right;
		font-size: 26rpx;
		font-weight: 800;
		color: #334155;
		word-break: break-all;
	}

	.edit-btn {
		margin-top: 28rpx;
		border-radius: 999rpx;
	}
</style>
