<template>
	<view class="edit-page">
		<view class="form-card">
			<view class="form-title">编辑资料</view>
			<view class="form-sub">更新昵称、头像和个人介绍，让你的主页更完整。</view>

			<uni-forms ref="formRef" :model="formData" :rules="rules" validate-trigger="blur" label-position="top" labelWidth="auto">
				<uni-forms-item label="昵称" name="nickname">
					<uni-easyinput v-model="formData.nickname" placeholder="请输入昵称"></uni-easyinput>
				</uni-forms-item>
				<uni-forms-item label="头像" name="avatar">
					<view class="avatar-uploader" @tap="chooseAvatar">
						<image v-if="formData.avatar" :src="formData.avatar" class="avatar-preview" mode="aspectFill"></image>
						<view v-else class="avatar-placeholder">
							<uni-icons type="plusempty" size="32" color="#94a3b8"></uni-icons>
							<text class="avatar-hint">点击选择头像</text>
						</view>
					</view>
				</uni-forms-item>
				<uni-forms-item label="个性签名" name="signature">
					<uni-easyinput type="textarea" v-model="formData.signature" placeholder="介绍一下你的方向或最近在做什么"></uni-easyinput>
				</uni-forms-item>
				<uni-forms-item label="性别" name="gender">
					<uni-data-checkbox v-model="formData.gender" :localdata="genderOptions" />
				</uni-forms-item>
				<uni-forms-item label="手机号" name="phone">
					<uni-easyinput v-model="formData.phone" placeholder="请输入手机"></uni-easyinput>
				</uni-forms-item>
				<uni-forms-item label="邮箱" name="email">
					<uni-easyinput v-model="formData.email" placeholder="请输入邮箱"></uni-easyinput>
				</uni-forms-item>
				<uni-forms-item label="毕业院校" name="college">
					<uni-easyinput v-model="formData.college" placeholder="请输入毕业院校"></uni-easyinput>
				</uni-forms-item>
				<uni-forms-item label="学历" name="education">
					<uni-easyinput v-model="formData.education" placeholder="请输入学历"></uni-easyinput>
				</uni-forms-item>
			</uni-forms>
		</view>

		<button class="save-btn snowy-btn-primary" :loading="saving" @tap="submit">保存资料</button>
	</view>
</template>

<script setup>
	import { reactive, ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import store from '@/store/index.js'
	import userCenterApi from '@/api/biz/user-center-api'

	const formRef = ref()
	const saving = ref(false)
	const formData = ref({
		nickname: '',
		avatar: '',
		signature: '',
		gender: '',
		phone: '',
		email: '',
		college: '',
		education: ''
	})

	const rules = reactive({
		phone: {
			rules: [{
				pattern: /^(13[0-9]|14[579]|15[0-3,5-9]|16[6]|17[0135678]|18[0-9]|19[89])\d{8}$/,
				errorMessage: '请填写符合要求的11位手机号'
			}]
		},
		email: {
			rules: [{
				pattern: /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/,
				errorMessage: '请填写正确的邮箱号'
			}]
		}
	})

	const genderOptions = uni.$snowy.tool.dictList('GENDER')

	onLoad(() => {
		const userInfo = store.getters.userInfo || {}
		formData.value = {
			nickname: userInfo.nickname || '',
			avatar: userInfo.avatar || '',
			signature: userInfo.signature || '',
			gender: userInfo.gender || '',
			phone: userInfo.phone || '',
			email: userInfo.email || '',
			college: userInfo.college || '',
			education: userInfo.education || ''
		}
	})

	const chooseAvatar = () => {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			success: async (res) => {
				const tempPath = res.tempFilePaths[0]
				try {
					uni.$snowy.modal.loading('上传中...')
					const url = await userCenterApi.updateAvatar({ filePath: tempPath })
					if (url) {
						formData.value.avatar = url
					}
				} catch (e) {
					console.error('头像上传失败', e)
					uni.$snowy.modal.msg('上传失败，请稍后重试')
				} finally {
					uni.$snowy.modal.closeLoading()
				}
			}
		})
	}

	const submit = () => {
		formRef.value.validate().then(async () => {
			saving.value = true
			try {
				await userCenterApi.updateUserProfile(formData.value)
				store.commit('SET_userInfo', {
					...(store.getters.userInfo || {}),
					...formData.value
				})
				uni.$snowy.modal.showToast('修改成功')
				uni.navigateBack({ delta: 1 })
			} catch (error) {
				console.error('更新个人资料失败:', error)
				uni.$snowy.modal.msg('修改失败，请稍后重试')
			} finally {
				saving.value = false
			}
		})
	}
</script>

<style lang="scss" scoped>
	.edit-page {
		min-height: 100vh;
		padding: 24rpx;
		background:
			radial-gradient(circle at 88% 0%, rgba(37, 99, 235, 0.18), transparent 32%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 48%, #ffffff 100%);
	}

	.form-card {
		padding: 30rpx;
		border-radius: 34rpx;
		border: 1rpx solid rgba(226, 232, 240, 0.94);
		background: rgba(255, 255, 255, 0.97);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, 0.08);
	}

	.form-title {
		font-size: 38rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.form-sub {
		margin-top: 10rpx;
		margin-bottom: 24rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: #64748b;
	}

	.save-btn {
		margin-top: 28rpx;
		border-radius: 999rpx;
	}

	.avatar-uploader {
		width: 160rpx;
		height: 160rpx;
		border-radius: 28rpx;
		overflow: hidden;
		border: 2rpx dashed #dbe4f0;
		background: #f8fafc;
		cursor: pointer;
	}

	.avatar-preview {
		width: 100%;
		height: 100%;
	}

	.avatar-placeholder {
		width: 100%;
		height: 100%;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
	}

	.avatar-hint {
		font-size: 20rpx;
		color: #94a3b8;
	}
</style>
