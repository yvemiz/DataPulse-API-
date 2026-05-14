<template>
	<view class="tabbar-shell">
		<view class="tabbar-bg"></view>
		<view class="tabbar-inner">
			<view
				v-for="(item, index) in leftItems"
				:key="item.pagePath"
				class="tab-item"
				:class="{ active: selectedIndex === item.index }"
				@tap="switchTab(item)">
				<image :src="selectedIndex === item.index ? item.selectedIconPath : item.iconPath" class="tab-icon" mode="aspectFit"></image>
				<text class="tab-text">{{ item.text }}</text>
			</view>

			<view class="publish-slot">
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

				<view class="publish-button" :class="{ active: panelVisible }" @tap="togglePanel">
					<uni-icons :type="panelVisible ? 'closeempty' : 'plusempty'" size="30" color="#ffffff"></uni-icons>
				</view>
				<text class="publish-text">发布</text>
			</view>

			<view
				v-for="(item, offset) in rightItems"
				:key="item.pagePath"
				class="tab-item"
				:class="{ active: selectedIndex === item.index }"
				@tap="switchTab(item)">
				<image :src="selectedIndex === item.index ? item.selectedIconPath : item.iconPath" class="tab-icon" mode="aspectFit"></image>
				<text class="tab-text">{{ item.text }}</text>
			</view>
		</view>

		<view v-if="panelVisible" class="overlay-mask" @tap="closePanel"></view>
	</view>
</template>

<script setup>
	import { computed, ref, toRefs } from 'vue'

	const props = defineProps({
		selectedIndex: {
			type: Number,
			default: 0
		}
	})

	const { selectedIndex } = toRefs(props)
	const panelVisible = ref(false)
	const tabList = ref([
		{
			index: 0,
			pagePath: '/pages/market/index',
			text: 'API 市场',
			iconPath: '/static/images/tabbar/home.png',
			selectedIconPath: '/static/images/tabbar/home_.png'
		},
		{
			index: 1,
			pagePath: '/pages/forum/index',
			text: '论坛',
			iconPath: '/static/images/tabbar/work.png',
			selectedIconPath: '/static/images/tabbar/work_.png'
		},
		{
			index: 2,
			pagePath: '/pages/msg/index',
			text: '消息',
			iconPath: '/static/images/tabbar/msg.png',
			selectedIconPath: '/static/images/tabbar/msg_.png'
		},
		{
			index: 3,
			pagePath: '/pages/mine/index',
			text: '我的',
			iconPath: '/static/images/tabbar/mine.png',
			selectedIconPath: '/static/images/tabbar/mine_.png'
		}
	])

	const leftItems = computed(() => tabList.value.slice(0, 2))
	const rightItems = computed(() => tabList.value.slice(2))

	const switchTab = (item) => {
		closePanel()
		if (!item || selectedIndex.value === item.index) {
			return
		}
		uni.switchTab({
			url: item.pagePath
		})
	}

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
	.tabbar-shell {
		position: relative;
	}

	.overlay-mask {
		position: fixed;
		inset: 0;
		z-index: 998;
		background: rgba(15, 23, 42, 0.18);
		backdrop-filter: blur(8rpx);
	}

	.tabbar-bg {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		height: calc(128rpx + env(safe-area-inset-bottom));
		background: #ffffff;
		border-top: 1rpx solid rgba(226, 232, 240, 0.96);
		box-shadow: 0 -6rpx 20rpx rgba(15, 23, 42, 0.05);
		z-index: 999;
	}

	.tabbar-inner {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		height: calc(128rpx + env(safe-area-inset-bottom));
		padding: 0 0 calc(0 + env(safe-area-inset-bottom));
		display: flex;
		align-items: stretch;
		z-index: 1000;
	}

	.tab-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
		padding-top: 8rpx;
	}

	.tab-icon {
		width: 44rpx;
		height: 44rpx;
	}

	.tab-text {
		font-size: 22rpx;
		font-weight: 600;
		color: #94a3b8;
	}

	.tab-item.active .tab-text {
		color: #2563eb;
	}

	.publish-slot {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: flex-end;
		padding-bottom: 6rpx;
	}

	.publish-button {
		width: 100rpx;
		height: 100rpx;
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
		transform: translateY(-18rpx);
	}

	.publish-button.active {
		transform: translateY(-18rpx) rotate(45deg) scale(1.03);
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
