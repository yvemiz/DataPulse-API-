<template>
	<view class="register-page">
		<view class="hero-card">
			<view class="brand-row">
				<view class="brand-logo">DP</view>
				<view>
					<view class="brand-name">DataPulse</view>
					<view class="brand-subtitle">{{sysBaseConfig.SNOWY_SYS_NAME}} {{sysBaseConfig.SNOWY_SYS_VERSION}}</view>
				</view>
			</view>
			<view class="hero-title">创建新账号</view>
			<view class="hero-desc">注册后可浏览 API 市场、参与论坛讨论、查看消息并管理个人资料。</view>
		</view>
		<view class="register-form">
			<view class="form-title">账号注册</view>
			<view class="form-desc">填写以下信息完成注册</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="person-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="registerForm.account" class="input" type="text" placeholder="请输入用户名" maxlength="30" />
			</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="locked-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="registerForm.password" :type="showPassword ? 'text' : 'password'" class="input" placeholder="请输入6-16位密码" maxlength="16" />
				<text class="pwd-toggle" @tap="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</text>
			</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="locked-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="registerForm.repassword" :type="showRepassword ? 'text' : 'password'" class="input" placeholder="请再次输入密码" maxlength="16" />
				<text class="pwd-toggle" @tap="showRepassword = !showRepassword">{{ showRepassword ? '隐藏' : '显示' }}</text>
			</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="map-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="registerForm.validCode" type="text" class="input" placeholder="请输入验证码" maxlength="4" />
				<image :src="validCodeBase64" @click="loginCaptcha" class="register-code-img" mode="scaleToFill"></image>
			</view>
			<view class="register-action">
				<tui-button margin="36rpx 0 0" background="#2563eb" color="#ffffff" :preventClick="true" :shadow="true" @click="handleRegister">注册</tui-button>
			</view>
			<view class="login-link" @tap="goLogin">已有账号？去登录</view>
		</view>
	</view>
</template>
<script setup>
	import { ref, computed } from 'vue'
	import loginApi from '@/api/auth/login-api'
	import smCrypto from '@/utils/sm-crypto'
	import store from '@/store'
	import config from '@/config'

	const validCodeBase64 = ref('')
	const showPassword = ref(false)
	const showRepassword = ref(false)
	const registerForm = ref({
		account: '',
		password: '',
		repassword: '',
		validCode: '',
		validCodeReqNo: '',
	})

	store.dispatch('GetSysBaseConfig')
	const sysBaseConfig = computed(() => {
		return store.getters.sysBaseConfig
	})

	const loginCaptcha = async () => {
		const data = await loginApi.getPicCaptcha()
		validCodeBase64.value = data?.validCodeBase64
		registerForm.value.validCodeReqNo = data?.validCodeReqNo
	}
	loginCaptcha()

	const goLogin = () => {
		uni.redirectTo({ url: '/pages/auth/login' })
	}

	const handleRegister = () => {
		if (registerForm.value.account === '') {
			uni.$snowy.modal.msgError('请输入用户名')
		} else if (registerForm.value.password === '') {
			uni.$snowy.modal.msgError('请输入密码')
		} else if (registerForm.value.password.length < 6 || registerForm.value.password.length > 16) {
			uni.$snowy.modal.msgError('密码长度为6-16位')
		} else if (registerForm.value.repassword === '') {
			uni.$snowy.modal.msgError('请再次输入密码')
		} else if (registerForm.value.password !== registerForm.value.repassword) {
			uni.$snowy.modal.msgError('两次输入的密码不一致')
		} else if (registerForm.value.validCode === '') {
			uni.$snowy.modal.msgError('请输入验证码')
		} else if (registerForm.value.validCode.length !== 4) {
			uni.$snowy.modal.msgError('验证码为4位')
		} else {
			doRegister()
		}
	}

	const doRegister = () => {
		loginApi.register({
			account: registerForm.value.account.trim(),
			password: smCrypto.doSm2Encrypt(registerForm.value.password),
			validCode: registerForm.value.validCode,
			validCodeReqNo: registerForm.value.validCodeReqNo,
		}).then(() => {
			uni.$snowy.modal.msgSuccess('注册成功！请登录')
			setTimeout(() => {
				uni.redirectTo({ url: '/pages/auth/login' })
			}, 1500)
		}).catch(() => {
			loginCaptcha()
			registerForm.value.validCode = ''
		})
	}
</script>
<style lang="scss" scoped>
	page {
		background-color: #eef6ff;
	}

	.register-page {
		min-height: 100vh;
		padding: 54rpx 30rpx 40rpx;
		box-sizing: border-box;
		background:
			radial-gradient(circle at 85% 4%, rgba(96, 165, 250, 0.32), transparent 30%),
			radial-gradient(circle at 5% 20%, rgba(14, 165, 233, 0.18), transparent 28%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 52%, #ffffff 100%);
	}

	.hero-card,
	.register-form {
		border: 1rpx solid rgba(148, 163, 184, 0.2);
		border-radius: 38rpx;
		background: rgba(255, 255, 255, 0.94);
		box-shadow: 0 24rpx 58rpx rgba(15, 23, 42, 0.12);
	}

	.hero-card {
		padding: 38rpx 34rpx;
		background:
			radial-gradient(circle at top right, rgba(37, 99, 235, 0.18), transparent 35%),
			linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(239, 246, 255, 0.92));
	}

	.brand-row {
		display: flex;
		align-items: center;
		gap: 18rpx;
	}

	.brand-logo {
		width: 72rpx;
		height: 72rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
		color: #ffffff;
		font-size: 28rpx;
		font-weight: 800;
		box-shadow: 0 16rpx 30rpx rgba(37, 99, 235, 0.24);
	}

	.brand-name {
		font-size: 34rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.brand-subtitle {
		margin-top: 4rpx;
		font-size: 22rpx;
		color: #64748b;
	}

	.hero-title {
		margin-top: 36rpx;
		font-size: 46rpx;
		line-height: 1.18;
		font-weight: 800;
		color: #0f172a;
	}

	.hero-desc {
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.75;
		color: #475569;
	}

	.register-form {
		margin: 32rpx auto 0;
		padding: 36rpx 30rpx;
		box-sizing: border-box;
	}

	.form-title {
		font-size: 34rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.form-desc {
		margin-top: 8rpx;
		margin-bottom: 26rpx;
		font-size: 24rpx;
		color: #64748b;
	}

	.input-item {
		margin: 22rpx auto;
		background-color: #f8fafc;
		border: 1rpx solid rgba(226, 232, 240, 0.96);
		border-radius: 24rpx;
		height: 96rpx;
		box-shadow: 0 10rpx 24rpx rgba(15, 23, 42, 0.05);

		.icon {
			margin-left: 24rpx;
		}

		.input {
			width: 100%;
			font-size: 28rpx;
			padding-left: 25rpx;
			color: #0f172a;
		}

		.register-code-img {
			cursor: pointer;
			width: 220rpx;
			height: 86rpx;
			margin-right: 6rpx;
			border-radius: 20rpx;
		}

		.pwd-toggle {
			font-size: 24rpx;
			color: #94a3b8;
			padding: 0 20rpx;
			flex-shrink: 0;
		}
	}

	.register-action {
		margin-top: 8rpx;
	}

	.login-link {
		margin-top: 28rpx;
		text-align: center;
		font-size: 26rpx;
		color: #2563eb;
	}
</style>
