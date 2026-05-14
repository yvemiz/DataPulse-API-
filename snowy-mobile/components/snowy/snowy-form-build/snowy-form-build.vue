<template>
	<uni-forms ref="dyFormRef" :model="localFormData" label-position="top" labelWidth="auto" validate-trigger="submit">
		<snowy-form-item 
			v-for="(fieldConfig, fieldConfigIndex) in fieldConfigs"
			:ref="`form-item-ref-${fieldConfigIndex}`"
			:key="`form-item-key-${fieldConfigIndex}`"
			:fieldConfig="fieldConfig"
			v-model:fieldData="localFormData[fieldConfig?.name]"
			:useDefault="useDefault">
		</snowy-form-item>
	</uni-forms>
</template>
<script setup>
	import { nextTick, reactive, ref, watch, getCurrentInstance, computed } from "vue"
	const emits = defineEmits(['update:formData'])
	const { proxy } = getCurrentInstance()
	const props = defineProps({
		formData: {
			type: Object,
			default: {},
			required: false
		},
		fieldConfigs: {
			type: Array,
			default: [],
			required: true
		},
		useDefault: {
			type: Boolean,
			default: false,
			required: false
		}
	})
	// 动态表单ref
	const dyFormRef = ref()
	// 表单的规则
	const localFormRules = ref({})
	// 表单数据
	const localFormData = ref({})
	// 双向数据绑定
	watch(() => props.formData, (newValue, oldValue) => {
		if (newValue && (JSON.stringify(newValue) !== JSON.stringify(localFormData.value))) {
			localFormData.value = JSON.parse(JSON.stringify(newValue))
		}
	}, {
		deep: true,
		immediate: true
	})
	watch(() => localFormData.value, (newValue, oldValue) => {
		// console.log('newValue', newValue)
		if (JSON.stringify(newValue) !== JSON.stringify(props.formData)) {
			emits('update:formData', newValue)
		}
	}, {
		deep: true,
		immediate: false
	})
	// 表单数据提取
	const formListEmitAndValidate = () => {
		const promiseList = []
		props.fieldConfigs.forEach((item, index) => {
			if (item.type === 'batch') {
				promiseList.push(new Promise((resolve, reject) => {
					// 验证多个batch字段
					proxy.$refs[`form-item-ref-${ index }`][0].formListValidate().then(result => {
						resolve(result)
					}).catch(err => {
						reject(err)
					})
				}))
			}
		})
		return new Promise((resolve, reject) => {
			Promise.all(promiseList).then((result) => {
				dyFormRef.value.validate().then(res => {
					resolve(localFormData.value)
				})
			}).catch(err => {
				reject(err)
			})
		})
	}
	defineExpose({
		formListEmitAndValidate
	})
</script>
<style lang="scss">
</style>