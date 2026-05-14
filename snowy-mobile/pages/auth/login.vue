<template>
	<view class="login-page">
		<view class="hero-card" @tap="logoTap">
			<view class="brand-row">
				<view class="brand-logo">DP</view>
				<view>
					<view class="brand-name">DataPulse</view>
					<view class="brand-subtitle">{{sysBaseConfig.SNOWY_SYS_NAME}} {{sysBaseConfig.SNOWY_SYS_VERSION}}</view>
				</view>
			</view>
			<view class="hero-title">连接 API 能力、开发经验与社区反馈</view>
			<view class="hero-desc">登录后可浏览 API 市场、参与论坛讨论、查看消息并管理个人资料。</view>
		</view>
		<view class="login-form">
			<view class="form-title">账号登录</view>
			<view class="form-desc">继续进入 DataPulse 移动端体验</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="person-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="loginForm.account" class="input" type="text" placeholder="请输入账号" maxlength="30" />
			</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="locked-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="loginForm.password" type="password" class="input" placeholder="请输入密码" maxlength="20" />
			</view>
			<view class="snowy-flex-v-center input-item">
				<uni-icons class="icon" type="map-filled" size="20" color="#2563eb"></uni-icons>
				<input v-model="loginForm.validCode" type="text" class="input" placeholder="请输入验证码" maxlength="4" />
				<image :src="validCodeBase64" @click="loginCaptcha" class="login-code-img" mode="scaleToFill"></image>
			</view>
			<view class="login-action">
				<tui-button margin="36rpx 0 0" background="#2563eb" color="#ffffff" :preventClick="true" :shadow="true" @click="handleLogin">登录</tui-button>
			</view>
			<view class="register-link" @tap="goRegister">没有账号？去注册</view>
		</view>
	</view>
</template>
<script setup>
	import { ref, computed } from 'vue'
	import loginApi from '@/api/auth/login-api'
	import store from '@/store'
	import config from '@/config'
	// 验证码
	const validCodeBase64 = ref("")
	// 登录表单
	const loginForm = ref({
		account: '',
		password: '',
		validCode: '',
		validCodeReqNo: '',
	})
	store.dispatch('GetSysBaseConfig')
	// 系统配置
	const sysBaseConfig = computed(() => {
		return store.getters.sysBaseConfig
	})
	// 点击logo
	const logoTap = () => {
		if (!config.ENABLE_CONFIG_PAGE) { return }
		uni.$snowy.tab.navigateTo('/pages/config/index')
	}
	
	// 获取图形验证码
	const loginCaptcha = async () => {
		const data = await loginApi.getPicCaptcha()
		validCodeBase64.value = data?.validCodeBase64
		loginForm.value.validCodeReqNo = data?.validCodeReqNo
	}
	loginCaptcha()

	// 去注册
	const goRegister = () => {
		uni.redirectTo({ url: '/pages/auth/register' })
	}

	// 登录方法
	const handleLogin = () => {
		if (loginForm.value.account === "") {
			uni.$snowy.modal.msgError("请输入账号")
		} else if (loginForm.value.password === "") {
			uni.$snowy.modal.msgError("请输入密码")
		} else if (loginForm.value.validCode === "") {
			uni.$snowy.modal.msgError("请输入验证码")
		} else {
			pwdLogin()
		}
	}
	// 密码登录
	const pwdLogin = () => {
		store.dispatch('Login', loginForm.value).then(() => {
			// 所有异步请求结束之后才能够进行下一步操作
			Promise.all([
				store.dispatch('GetUserInfo'),
				store.dispatch('GetDictTypeTreeData'),
			]).then((result) => {
				// #ifdef H5
				const { searchQuery, hashQuery } = uni.$xeu.parseUrl(location.href)
				if (searchQuery.redirect) {
					uni.$snowy.tab.reLaunch(searchQuery.redirect)
				} else if (hashQuery.redirect) {
					uni.$snowy.tab.reLaunch(hashQuery.redirect)
				} else {
					// #endif
					uni.$snowy.tab.reLaunch(config.HAS_TOKEN_BACK_URL)
					// #ifdef H5
				}
				// #endif
			}).catch(err => {
				loginCaptcha()
				loginForm.value.validCode = ""
			})
		}).catch(err => {
			loginCaptcha()
			loginForm.value.validCode = ""
		})
	}
</script>
<style lang="scss" scoped>
	page {
		background-color: #eef6ff;
	}

	.login-page {
		min-height: 100vh;
		padding: 54rpx 30rpx 40rpx;
		box-sizing: border-box;
		background:
			radial-gradient(circle at 85% 4%, rgba(96, 165, 250, 0.32), transparent 30%),
			radial-gradient(circle at 5% 20%, rgba(14, 165, 233, 0.18), transparent 28%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 52%, #ffffff 100%);
	}

	.hero-card,
	.login-form {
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

	.login-form {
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

			.login-code-img {
				cursor: pointer;
				width: 220rpx;
				height: 86rpx;
				margin-right: 6rpx;
				border-radius: 20rpx;
			}
		}

	.login-action {
		margin-top: 8rpx;
	}

	.register-link {
		margin-top: 28rpx;
		text-align: center;
		font-size: 26rpx;
		color: #2563eb;
	}
</style>
