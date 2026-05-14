<template>
	<view>
		<view v-if="panelVisible" class="publish-overlay" @tap="closePanel"></view>

		<view v-if="panelVisible" class="publish-panel">
			<view class="panel-header">
				<text class="panel-title">发布中心</text>
				<text class="panel-subtitle">选择你想发布的内容类型</text>
			</view>
			<view class="panel-action api" @tap="navigateTo('/pages/market/publish')">
				<view class="panel-icon">
					<uni-icons type="gear-filled" size="22" color="#ffffff"></uni-icons>
				</view>
				<view class="panel-copy">
					<text class="panel-action-title">发布 API</text>
					<text class="panel-action-desc">提交接口能力、参数说明和接入地址</text>
				</view>
				<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
			</view>
			<view class="panel-action forum" @tap="navigateTo('/pages/forum/publish')">
				<view class="panel-icon">
					<uni-icons type="chatboxes-filled" size="22" color="#ffffff"></uni-icons>
				</view>
				<view class="panel-copy">
					<text class="panel-action-title">发布论坛</text>
					<text class="panel-action-desc">分享经验、提问讨论或记录实践内容</text>
				</view>
				<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
			</view>
		</view>

		<view class="publish-btn" :class="{ active: panelVisible }" @tap="togglePanel">
			<uni-icons :type="panelVisible ? 'closeempty' : 'plusempty'" size="30" color="#ffffff"></uni-icons>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'

	const panelVisible = ref(false)

	const togglePanel = () => {
		panelVisible.value = !panelVisible.value
	}

	const closePanel = () => {
		panelVisible.value = false
	}

	const navigateTo = (url) => {
		closePanel()
		uni.navigateTo({ url })
	}
</script>

<style lang="scss" scoped>
	.publish-overlay {
		position: fixed;
		inset: 0;
		z-index: 998;
		background: rgba(15, 23, 42, 0.18);
		backdrop-filter: blur(8rpx);
	}

	.publish-btn {
		position: fixed;
		left: 50%;
		bottom: calc(18rpx + env(safe-area-inset-bottom));
		transform: translateX(-50%);
		width: 104rpx;
		height: 104rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		background:
			radial-gradient(circle at 30% 28%, rgba(255, 255, 255, 0.42), transparent 36%),
			linear-gradient(135deg, #2563eb, #0ea5e9);
		box-shadow:
			0 18rpx 36rpx rgba(37, 99, 235, 0.3),
			0 0 0 8rpx rgba(255, 255, 255, 0.98);
		z-index: 1000;
	}

	.publish-btn.active {
		transform: translateX(-50%) rotate(45deg) scale(1.03);
	}

	.publish-panel {
		position: fixed;
		left: 50%;
		bottom: calc(160rpx + env(safe-area-inset-bottom));
		transform: translateX(-50%);
		width: 600rpx;
		padding: 28rpx;
		border-radius: 34rpx;
		background: rgba(255, 255, 255, 0.98);
		border: 1rpx solid rgba(226, 232, 240, 0.95);
		box-shadow: 0 24rpx 64rpx rgba(15, 23, 42, 0.18);
		z-index: 1001;
	}

	.panel-header {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.panel-title {
		font-size: 32rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.panel-subtitle {
		font-size: 24rpx;
		line-height: 1.6;
		color: #64748b;
	}

	.panel-action {
		margin-top: 20rpx;
		display: flex;
		align-items: center;
		gap: 18rpx;
		padding: 22rpx;
		border-radius: 26rpx;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
	}

	.panel-action.api .panel-icon {
		background: linear-gradient(135deg, #2563eb, #0ea5e9);
	}

	.panel-action.forum .panel-icon {
		background: linear-gradient(135deg, #f97316, #f59e0b);
	}

	.panel-icon {
		width: 80rpx;
		height: 80rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.panel-copy {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.panel-action-title {
		font-size: 28rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.panel-action-desc {
		font-size: 23rpx;
		line-height: 1.6;
		color: #64748b;
	}
</style>
