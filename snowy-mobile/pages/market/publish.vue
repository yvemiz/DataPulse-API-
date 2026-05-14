<template>
	<view class="publish-page" :class="themeClass">
		<view class="hero-card">
			<view class="hero-title">发布 {{ isMcp ? 'MCP 服务' : 'API' }}</view>
			<view class="hero-desc">{{ isMcp ? '配置 MCP Server 的连接地址和暴露的工具列表，提交到市场展示。' : '整理接口能力、参数信息和调用方式，提交到 API 市场里展示。' }}</view>
			<view class="hero-steps">
				<text
					v-for="item in protocolOptions"
					:key="item.value"
					:class="{ active: apiForm.protocolType === item.value }"
					@tap="apiForm.protocolType = item.value">{{ item.label }}</text>
			</view>
		</view>

		<view class="form-card">
			<view class="section-title">基础信息</view>

			<view class="field-block">
				<text class="field-label">{{ isMcp ? 'MCP 名称' : 'API 名称' }}</text>
				<input v-model.trim="apiForm.apiName" class="text-field" maxlength="60" :placeholder="isMcp ? '例如：天气查询 MCP 服务' : '例如：智能客服对话接口'" />
			</view>

			<view class="field-grid">
				<view class="field-block">
					<text class="field-label">所属分类</text>
					<picker :range="categoryOptions" range-key="label" @change="handleCategoryChange">
						<view class="picker-field">
							<text :class="apiForm.categoryId ? 'field-value' : 'field-placeholder'">
								{{ selectedCategoryLabel || '请选择 API 分类' }}
							</text>
							<uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
						</view>
					</picker>
				</view>

				<view class="field-block">
					<text class="field-label">收费类型</text>
					<view class="segmented">
						<view
							v-for="item in freeFlagOptions"
							:key="item.value"
							class="segmented-item"
							:class="{ active: apiForm.freeFlag === item.value }"
							@tap="setFreeFlag(item.value)">
							{{ item.label }}
						</view>
					</view>
				</view>
			</view>

			<view class="price-box">
				<view class="field-block price-field">
					<text class="field-label">价格</text>
					<view class="price-input-wrap" :class="{ disabled: apiForm.freeFlag === 1 }">
						<text class="currency">¥</text>
						<input
							v-model.trim="apiForm.price"
							class="price-input"
							type="digit"
							:disabled="apiForm.freeFlag === 1"
							placeholder="请输入价格" />
					</view>
				</view>
				<view class="price-preview-card">
					<text class="price-preview-label">当前价格展示</text>
					<text class="price-preview-value">{{ apiPriceLabel }}</text>
					<text class="price-preview-desc">
						{{ apiForm.freeFlag === 1 ? '用户侧会显示为免费接口' : '用户侧会显示为收费接口' }}
					</text>
				</view>
			</view>

			<view class="field-block">
				<text class="field-label">一句话描述</text>
				<input v-model.trim="apiForm.shortDesc" class="text-field" maxlength="80" placeholder="用一句话说明接口价值" />
			</view>

			<view class="field-block">
				<text class="field-label">封面图片</text>
				<view class="cover-uploader" @tap="chooseCover">
					<image v-if="apiForm.img" :src="apiForm.img" mode="aspectFill" class="cover-preview"></image>
					<view v-else class="cover-placeholder">
						<uni-icons type="image" size="32" color="#94a3b8"></uni-icons>
						<text class="cover-hint">点击选择封面</text>
					</view>
				</view>
			</view>
		</view>

		<view v-if="isMcp" class="form-card">
			<view class="section-title">MCP 接入信息</view>
			<view class="field-block">
				<text class="field-label">MCP Server URL</text>
				<input v-model.trim="apiForm.mcpServerUrl" class="text-field" placeholder="https://mcp.example.com/sse" />
				<text class="field-tip">MCP Server 的 SSE 端点地址</text>
			</view>
			<view class="field-block">
				<text class="field-label">扩展信息</text>
				<input v-model.trim="apiForm.extInfo" class="text-field" maxlength="60" placeholder="提供方、版本号或来源说明（可选）" />
			</view>
			<view class="subsection">
				<view class="subsection-header">
					<text class="subsection-title">MCP Tools</text>
					<text class="section-action" @tap="addMcpTool">新增 Tool</text>
				</view>
				<view v-for="(tool, index) in mcpTools" :key="index" class="dynamic-card soft mcp-tool-card">
					<view class="dynamic-top">
						<text class="dynamic-title">Tool {{ index + 1 }}</text>
						<text class="remove-text" @tap="removeMcpTool(index)">删除</text>
					</view>
					<input v-model.trim="tool.name" class="text-field" maxlength="40" placeholder="Tool 名称" />
					<textarea v-model.trim="tool.description" class="textarea-field short" maxlength="200" auto-height placeholder="Tool 描述"></textarea>
					<textarea v-model.trim="tool.inputSchema" class="textarea-field json" maxlength="2000" auto-height placeholder='Input Schema (JSON)，例如：{"type":"object","properties":{"param1":{"type":"string"}}}'></textarea>
				</view>
				<text v-if="!mcpTools.length" class="empty-tip">至少添加一个 Tool，描述 MCP Server 暴露的能力</text>
			</view>
		</view>

		<view v-if="!isMcp" class="form-card">
			<view class="section-title">调用信息</view>

			<view class="field-block">
				<text class="field-label">调用地址</text>
				<input v-model.trim="apiForm.callUrl" class="text-field" placeholder="https://api.example.com/v1/chat" />
			</view>

			<view class="field-grid">
				<view class="field-block">
					<text class="field-label">请求方式</text>
					<view class="segmented">
						<view
							v-for="item in requestMethodOptions"
							:key="item"
							class="segmented-item"
							:class="{ active: apiForm.requestMethod === item }"
							@tap="apiForm.requestMethod = item">
							{{ item }}
						</view>
					</view>
				</view>

				<view class="field-block">
					<text class="field-label">返回类型</text>
					<input v-model.trim="apiForm.responseType" class="text-field" maxlength="20" placeholder="JSON" />
				</view>
			</view>

			<view class="field-block">
				<text class="field-label">服务提供方</text>
				<input v-model.trim="apiForm.extInfo" class="text-field" maxlength="60" placeholder="可选，例如：OpenAI / 自建服务" />
			</view>
		</view>

		<view class="form-card">
			<view class="section-title">详细描述</view>
			<textarea
				v-model.trim="apiForm.descriptionText"
				class="textarea-field large"
				maxlength="4000"
				auto-height
				placeholder="介绍 API 能做什么、适合谁使用、接入亮点和使用建议"></textarea>
		</view>

		<view class="form-card">
			<view class="section-head">
				<view class="section-title">应用场景</view>
				<text class="section-action" @tap="addScenario">添加</text>
			</view>
			<view v-for="(scenario, index) in scenarios" :key="index" class="dynamic-card">
				<view class="dynamic-top">
					<text class="dynamic-title">场景 {{ index + 1 }}</text>
					<text class="remove-text" @tap="removeScenario(index)">删除</text>
				</view>
				<input v-model.trim="scenario.title" class="text-field" maxlength="40" placeholder="例如：智能客服" />
				<textarea v-model.trim="scenario.description" class="textarea-field short" maxlength="200" auto-height placeholder="描述该场景下的使用价值"></textarea>
			</view>
		</view>

		<view class="form-card">
			<view class="section-head">
				<view class="section-title">请求头</view>
				<text class="section-action" @tap="addHeader">添加</text>
			</view>
			<view v-for="(header, index) in requestHeaders" :key="index" class="dynamic-card soft">
				<view class="dynamic-top">
					<text class="dynamic-title">请求头 {{ index + 1 }}</text>
					<text class="remove-text" @tap="removeHeader(index)">删除</text>
				</view>
				<input v-model.trim="header.name" class="text-field" maxlength="40" placeholder="Header 名称" />
				<input v-model.trim="header.value" class="text-field top-gap" maxlength="120" placeholder="Header 值" />
			</view>
		</view>

		<view class="form-card">
			<view class="section-head">
				<view class="section-title">请求参数</view>
				<text class="section-action" @tap="addParam">添加</text>
			</view>
			<view v-for="(param, index) in requestParams" :key="index" class="dynamic-card soft">
				<view class="dynamic-top">
					<text class="dynamic-title">参数 {{ index + 1 }}</text>
					<text class="remove-text" @tap="removeParam(index)">删除</text>
				</view>
				<input v-model.trim="param.name" class="text-field" maxlength="40" placeholder="参数名" />
				<view class="field-grid">
					<input v-model.trim="param.type" class="text-field" maxlength="20" placeholder="类型，如 string" />
					<view class="segmented compact">
						<view
							class="segmented-item"
							:class="{ active: param.required }"
							@tap="param.required = true">
							必填
						</view>
						<view
							class="segmented-item"
							:class="{ active: !param.required }"
							@tap="param.required = false">
							选填
						</view>
					</view>
				</view>
				<input v-model.trim="param.desc" class="text-field top-gap" maxlength="120" placeholder="参数说明" />
				<input v-model.trim="param.example" class="text-field top-gap" maxlength="120" placeholder="示例值，可选" />
			</view>
		</view>

		<view class="form-card">
			<view class="section-head">
				<view class="section-title">标签</view>
				<text class="section-action" @tap="addTag">添加</text>
			</view>
			<view class="tag-entry">
				<input v-model.trim="newTag" class="text-field" maxlength="20" placeholder="输入标签后点添加" />
			</view>
			<view class="tag-list">
				<view v-for="(tag, index) in tags" :key="`${tag}-${index}`" class="tag-chip">
					<text>{{ tag }}</text>
					<text class="tag-close" @tap="removeTag(index)">×</text>
				</view>
				<text v-if="!tags.length" class="empty-tip">至少添加一个标签，方便搜索和分类。</text>
			</view>
		</view>

		<view class="action-row">
			<button class="ghost-btn snowy-btn-grey" @tap="resetForm">清空内容</button>
			<button class="primary-btn snowy-btn-primary" :loading="submitting" @tap="handlePublish">提交 {{ isMcp ? 'MCP' : 'API' }}</button>
		</view>
	</view>
</template>

<script setup>
	import { computed, onMounted, ref } from 'vue'
	import apiMarketApi from '@/api/biz/api-market-api'
	import { applyThemeChrome, getThemeClass } from '@/utils/theme'

	const createApiForm = () => ({
		apiName: '',
		categoryId: '',
		img: '',
		descriptionText: '',
		shortDesc: '',
		freeFlag: 1,
		price: '0',
		protocolType: 0,
		callUrl: '',
		requestMethod: 'POST',
		responseType: 'JSON',
		extInfo: '',
		mcpServerUrl: '',
	})

	const apiForm = ref(createApiForm())
	const mcpTools = ref([])
	const categoryOptions = ref([])
	const submitting = ref(false)
	const protocolOptions = [
		{ label: 'REST API', value: 0 },
		{ label: 'MCP Server', value: 1 }
	]
	const freeFlagOptions = [
		{ label: '免费', value: 1 },
		{ label: '付费', value: 0 }
	]
	const requestMethodOptions = ['GET', 'POST', 'PUT', 'DELETE']
	const scenarios = ref([{ title: '', description: '' }])
	const requestHeaders = ref([{ name: '', value: '' }])
	const requestParams = ref([{ name: '', type: 'string', required: false, desc: '', example: '' }])
	const tags = ref([])
	const newTag = ref('')
	const themeClass = computed(() => getThemeClass())
	const isMcp = computed(() => Number(apiForm.value.protocolType) === 1)

	const selectedCategoryLabel = computed(() => {
		return categoryOptions.value.find(item => item.value === apiForm.value.categoryId)?.label || ''
	})

	const apiPriceLabel = computed(() => {
		if (Number(apiForm.value.freeFlag) === 1) return '免费'
		return `¥${Number(apiForm.value.price || 0).toFixed(2)}`
	})

	const setFreeFlag = (value) => {
		apiForm.value.freeFlag = value
		if (Number(value) === 1) {
			apiForm.value.price = '0'
		}
	}

	const loadCategoryOptions = async () => {
		try {
			const res = await apiMarketApi.categoryList()
			const rawList = Array.isArray(res) ? res : (res?.records || res?.data || [])
			categoryOptions.value = rawList
				.sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
				.map(item => ({
					label: item.label,
					value: item.categoryId
				}))
		} catch (error) {
			console.error('加载 API 分类失败:', error)
			uni.$snowy.modal.msg('API 分类加载失败')
		}
	}

	const handleCategoryChange = (event) => {
		const index = Number(event.detail.value)
		const selected = categoryOptions.value[index]
		if (selected) {
			apiForm.value.categoryId = selected.value
		}
	}

	const addScenario = () => {
		scenarios.value.push({ title: '', description: '' })
	}

	const removeScenario = (index) => {
		if (scenarios.value.length === 1) {
			uni.$snowy.modal.msg('至少保留一个应用场景')
			return
		}
		scenarios.value.splice(index, 1)
	}

	const addHeader = () => {
		requestHeaders.value.push({ name: '', value: '' })
	}

	const removeHeader = (index) => {
		if (requestHeaders.value.length === 1) {
			uni.$snowy.modal.msg('至少保留一个请求头')
			return
		}
		requestHeaders.value.splice(index, 1)
	}

	const addParam = () => {
		requestParams.value.push({ name: '', type: 'string', required: false, desc: '', example: '' })
	}

	const removeParam = (index) => {
		if (requestParams.value.length === 1) {
			uni.$snowy.modal.msg('至少保留一个请求参数')
			return
		}
		requestParams.value.splice(index, 1)
	}

	const addTag = () => {
		const value = newTag.value.trim()
		if (!value) {
			uni.$snowy.modal.msg('请输入标签内容')
			return
		}
		if (tags.value.includes(value)) {
			uni.$snowy.modal.msg('该标签已存在')
			return
		}
		tags.value.push(value)
		newTag.value = ''
	}

	const removeTag = (index) => {
		tags.value.splice(index, 1)
	}

	const escapeHtml = (text) => {
		return text
			.replace(/&/g, '&amp;')
			.replace(/</g, '&lt;')
			.replace(/>/g, '&gt;')
			.replace(/"/g, '&quot;')
			.replace(/'/g, '&#39;')
	}

	const plainTextToHtml = (text) => {
		return text
			.split(/\n{2,}/)
			.map(block => `<p>${escapeHtml(block).replace(/\n/g, '<br/>')}</p>`)
			.join('')
	}

	const addMcpTool = () => {
		mcpTools.value.push({ name: '', description: '', inputSchema: '' })
	}

	const removeMcpTool = (index) => {
		mcpTools.value.splice(index, 1)
	}

	const resetForm = () => {
		apiForm.value = createApiForm()
		mcpTools.value = []
		scenarios.value = [{ title: '', description: '' }]
		requestHeaders.value = [{ name: '', value: '' }]
		requestParams.value = [{ name: '', type: 'string', required: false, desc: '', example: '' }]
		tags.value = []
		newTag.value = ''
	}

	const tryParseJson = (str) => {
		if (!str) return {}
		try {
			return JSON.parse(str)
		} catch (e) {
			return {}
		}
	}

	const chooseCover = () => {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			success: (res) => {
				const tempPath = res.tempFilePaths[0]
				apiForm.value.img = tempPath
			}
		})
	}

	const handlePublish = async () => {
		if (!apiForm.value.apiName) {
			uni.$snowy.modal.msg(isMcp.value ? '请输入 MCP 名称' : '请输入 API 名称')
			return
		}
		if (!apiForm.value.categoryId) {
			uni.$snowy.modal.msg('请选择分类')
			return
		}
		if (isMcp.value) {
			if (!apiForm.value.mcpServerUrl) {
				uni.$snowy.modal.msg('请输入 MCP Server URL')
				return
			}
		} else {
			if (!apiForm.value.descriptionText) {
				uni.$snowy.modal.msg('请输入 API 描述')
				return
			}
			if (!apiForm.value.callUrl) {
				uni.$snowy.modal.msg('请输入 API 调用地址')
				return
			}
		}
		if (!tags.value.length) {
			uni.$snowy.modal.msg('请至少添加一个标签')
			return
		}
		if (Number(apiForm.value.freeFlag) === 1 && Number(apiForm.value.price) !== 0) {
			uni.$snowy.modal.msg('免费 API 的价格必须为 0')
			return
		}
		if (Number(apiForm.value.freeFlag) === 0 && Number(apiForm.value.price) <= 0) {
			uni.$snowy.modal.msg('付费 API 请输入大于 0 的价格')
			return
		}

		const validScenarios = scenarios.value.filter(item => item.title && item.description)
		const validHeaders = requestHeaders.value.filter(item => item.name && item.value)
		const validParams = requestParams.value.filter(item => item.name)

		const headerObject = {}
		validHeaders.forEach(item => {
			headerObject[item.name] = item.value
		})

		submitting.value = true
		try {
			const payload = {
				apiName: apiForm.value.apiName,
				categoryId: apiForm.value.categoryId,
				description: isMcp.value ? '' : plainTextToHtml(apiForm.value.descriptionText),
				shortDesc: apiForm.value.shortDesc,
				img: apiForm.value.img,
				scenarios: validScenarios.length ? JSON.stringify(validScenarios) : '',
				tags: JSON.stringify(tags.value),
				freeFlag: apiForm.value.freeFlag,
				price: Number(apiForm.value.freeFlag) === 1 ? 0 : Number(apiForm.value.price),
				protocolType: isMcp.value ? 1 : 0,
			}
			if (isMcp.value) {
				payload.callUrl = ''
				payload.requestMethod = ''
				payload.responseType = ''
				payload.requestHeaders = ''
				payload.requestParams = ''
				payload.params = ''
				payload.extInfo = JSON.stringify({
					mcpServerUrl: apiForm.value.mcpServerUrl,
					mcpTools: mcpTools.value.filter(t => t.name).map(t => ({
						name: t.name,
						description: t.description,
						input_schema: t.inputSchema ? tryParseJson(t.inputSchema) : {}
					}))
				})
			} else {
				payload.callUrl = apiForm.value.callUrl
				payload.requestMethod = apiForm.value.requestMethod
				payload.responseType = apiForm.value.responseType
				payload.requestHeaders = validHeaders.length ? JSON.stringify(headerObject) : ''
				payload.requestParams = validParams.length ? JSON.stringify(validParams) : ''
				payload.params = validParams.length ? JSON.stringify(validParams) : ''
				payload.extInfo = apiForm.value.extInfo ? JSON.stringify({ provider: apiForm.value.extInfo }) : ''
			}
			await apiMarketApi.apiCreateAndSubmit(payload)
			uni.$snowy.modal.msg(isMcp.value ? 'MCP 已提交' : 'API 已提交')
			resetForm()
			setTimeout(() => {
				uni.navigateBack()
			}, 400)
		} catch (error) {
			console.error('提交失败:', error)
			uni.$snowy.modal.msg('提交失败，请稍后重试')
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
		padding: 22rpx 22rpx calc(150rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background:
			radial-gradient(circle at 92% 0%, rgba(37, 99, 235, 0.2), transparent 28%),
			radial-gradient(circle at 0% 18%, rgba(14, 165, 233, 0.12), transparent 30%),
			linear-gradient(180deg, #eef6ff 0%, #f8fafc 45%, #ffffff 100%);
	}

	.hero-card,
	.form-card {
		border-radius: 34rpx;
		border: 1rpx solid rgba(226, 232, 240, 0.92);
		background: rgba(255, 255, 255, 0.97);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, 0.09);
	}

	.hero-card {
		padding: 34rpx 30rpx 28rpx;
		background:
			radial-gradient(circle at top right, rgba(125, 211, 252, 0.26), transparent 34%),
			linear-gradient(135deg, #2563eb, #0f172a);
		color: #ffffff;
		position: relative;
		overflow: hidden;
	}

	.hero-card::after {
		content: '';
		position: absolute;
		right: -34rpx;
		bottom: -54rpx;
		width: 210rpx;
		height: 210rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.08);
	}

	.hero-title {
		position: relative;
		z-index: 1;
		font-size: 44rpx;
		font-weight: 900;
		letter-spacing: 1rpx;
	}

	.hero-desc {
		position: relative;
		z-index: 1;
		margin-top: 12rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: rgba(226, 232, 240, 0.92);
	}

	.hero-steps {
		position: relative;
		z-index: 1;
		margin-top: 24rpx;
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}

	.hero-steps text {
		padding: 10rpx 16rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.14);
		border: 1rpx solid rgba(255, 255, 255, 0.16);
		color: rgba(255, 255, 255, 0.92);
		font-size: 22rpx;
		font-weight: 700;
	}

	.hero-steps text.active {
		background: rgba(255, 255, 255, 0.95);
		color: #2563eb;
	}

	.form-card {
		margin-top: 22rpx;
		padding: 30rpx 26rpx;
	}

	.section-title {
		display: flex;
		align-items: center;
		gap: 12rpx;
		font-size: 32rpx;
		font-weight: 900;
		color: #0f172a;
	}

	.section-title::before {
		content: '';
		width: 10rpx;
		height: 32rpx;
		border-radius: 999rpx;
		background: linear-gradient(180deg, #2563eb, #0ea5e9);
	}

	.section-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.section-action {
		font-size: 24rpx;
		font-weight: 700;
		color: #2563eb;
	}

	.field-grid {
		display: grid;
		grid-template-columns: 1fr;
		gap: 0;
	}

	.field-block {
		margin-top: 26rpx;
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
		border-radius: 26rpx;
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
		height: 96rpx;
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
		margin-top: 14rpx;
	}

	.textarea-field.large {
		min-height: 340rpx;
	}

	.preview-image {
		width: 100%;
		height: 320rpx;
		margin-top: 18rpx;
		border-radius: 24rpx;
		background: #dbeafe;
	}

	.segmented {
		display: flex;
		gap: 12rpx;
		flex-wrap: nowrap;
	}

	.segmented.compact .segmented-item {
		flex: 1;
		min-width: 0;
	}

	.segmented-item {
		flex: 1;
		min-width: 0;
		height: 88rpx;
		padding: 0 24rpx;
		border-radius: 22rpx;
		border: 1rpx solid #dbe4f0;
		background: #f8fafc;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 26rpx;
		font-weight: 700;
		color: #64748b;
	}

	.segmented-item.active {
		border-color: #93c5fd;
		background: #dbeafe;
		color: #1d4ed8;
	}

	.price-box {
		margin-top: 2rpx;
		display: grid;
		grid-template-columns: 1fr;
		gap: 18rpx;
	}

	.price-field {
		margin-top: 24rpx;
	}

	.price-input-wrap {
		height: 92rpx;
		padding: 0 22rpx;
		border-radius: 24rpx;
		border: 1rpx solid #dbe4f0;
		background: #f8fafc;
		display: flex;
		align-items: center;
		gap: 12rpx;
		box-sizing: border-box;
	}

	.price-input-wrap.disabled {
		background: #eef2f7;
		color: #94a3b8;
	}

	.currency {
		font-size: 30rpx;
		font-weight: 900;
		color: #2563eb;
	}

	.price-input {
		flex: 1;
		min-width: 0;
		height: 88rpx;
		font-size: 30rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.price-preview-card {
		min-height: 112rpx;
		padding: 22rpx 24rpx;
		border-radius: 28rpx;
		background:
			radial-gradient(circle at 96% 0%, rgba(37, 99, 235, 0.12), transparent 42%),
			linear-gradient(135deg, #eff6ff, #f8fafc);
		border: 1rpx solid #bfdbfe;
		display: flex;
		flex-direction: column;
		justify-content: center;
		gap: 6rpx;
		box-sizing: border-box;
	}

	.price-preview-label {
		font-size: 22rpx;
		color: #64748b;
	}

	.price-preview-value {
		font-size: 34rpx;
		font-weight: 900;
		color: #1d4ed8;
	}

	.price-preview-desc {
		font-size: 22rpx;
		line-height: 1.45;
		color: #64748b;
	}

	.dynamic-card {
		margin-top: 20rpx;
		padding: 24rpx;
		border-radius: 28rpx;
		background: #f8fafc;
		border: 1rpx solid #e2e8f0;
	}

	.dynamic-card.soft {
		background: #fbfdff;
	}

	.dynamic-top {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 18rpx;
	}

	.dynamic-title {
		font-size: 25rpx;
		font-weight: 700;
		color: #334155;
	}

	.remove-text {
		font-size: 23rpx;
		font-weight: 700;
		color: #ef4444;
	}

	.top-gap {
		margin-top: 14rpx;
	}

	.tag-entry {
		margin-top: 20rpx;
	}

	.tag-list {
		margin-top: 18rpx;
		display: flex;
		flex-wrap: wrap;
		gap: 14rpx;
	}

	.tag-chip {
		display: inline-flex;
		align-items: center;
		gap: 12rpx;
		padding: 14rpx 18rpx;
		border-radius: 999rpx;
		background: #dbeafe;
		color: #1d4ed8;
		font-size: 24rpx;
		font-weight: 700;
	}

	.tag-close {
		font-size: 28rpx;
		line-height: 1;
	}

	.empty-tip {
		font-size: 24rpx;
		color: #94a3b8;
		line-height: 1.6;
	}

	.subsection {
		margin-top: 26rpx;
	}

	.subsection-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 18rpx;
	}

	.subsection-title {
		font-size: 28rpx;
		font-weight: 800;
		color: #0f172a;
	}

	.field-tip {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #94a3b8;
		line-height: 1.5;
	}

	.textarea-field.json {
		min-height: 140rpx;
		margin-top: 14rpx;
		font-family: monospace;
		font-size: 24rpx;
	}

	.mcp-tool-card {
		margin-top: 20rpx;
	}

	.empty-tip {
		font-size: 24rpx;
		color: #94a3b8;
		line-height: 1.6;
	}

	.action-row {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 30;
		display: flex;
		gap: 18rpx;
		margin: 0;
		padding: 18rpx 22rpx calc(18rpx + env(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.96);
		border-top: 1rpx solid rgba(226, 232, 240, 0.96);
		box-shadow: 0 -14rpx 34rpx rgba(15, 23, 42, 0.08);
		backdrop-filter: blur(12rpx);
	}

	.action-row button {
		flex: 1;
		border-radius: 999rpx;
		height: 86rpx;
		line-height: 86rpx;
	}
.cover-uploader {
	width: 100%;
	height: 260rpx;
	border-radius: 24rpx;
	overflow: hidden;
	border: 2rpx dashed #dbe4f0;
	background: #f8fafc;
	cursor: pointer;
	margin-top: 14rpx;
}

.cover-preview {
	width: 100%;
	height: 100%;
}

.cover-placeholder {
	width: 100%;
	height: 100%;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 10rpx;
}

.cover-hint {
	font-size: 24rpx;
	color: #94a3b8;
}
</style>
