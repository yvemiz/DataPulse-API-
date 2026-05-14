<script setup>
	import { onLaunch } from '@dcloudio/uni-app'
	import store from '@/store'
	import { checkPermission } from '@/utils/auth'
	import { applyThemeChrome } from '@/utils/theme'
	applyThemeChrome(store.getters.themeMode)
	// #ifdef H5
	import { getH5RouteByUrl } from '@/utils/common'
	checkPermission(getH5RouteByUrl())
	//#endif
	// #ifndef H5
	checkPermission('/')
	// #endif
</script>
<style lang="scss">
	@import '@/static/scss/index.scss';
</style>
