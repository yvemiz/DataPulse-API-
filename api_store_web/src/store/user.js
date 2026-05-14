// stores/user.js
import { defineStore } from 'pinia'

const USER_STORAGE_KEY = 'api_store_user'

const getDefaultState = () => ({
    userId: '',
    username: '游客',
    token: '',
    account: '',
    email: '',
    permissions: []
})

const loadPersistedUser = () => {
    try {
        const raw = localStorage.getItem(USER_STORAGE_KEY)
        if (!raw) return getDefaultState()

        const parsed = JSON.parse(raw)
        return {
            ...getDefaultState(),
            ...parsed,
            permissions: Array.isArray(parsed?.permissions) ? parsed.permissions : []
        }
    } catch (error) {
        console.error('读取本地登录态失败:', error)
        return getDefaultState()
    }
}

const persistUser = (state) => {
    localStorage.setItem(
        USER_STORAGE_KEY,
        JSON.stringify({
            userId: state.userId,
            username: state.username,
            token: state.token,
            account: state.account,
            email: state.email,
            permissions: state.permissions
        })
    )
}

const clearPersistedUser = () => {
    localStorage.removeItem(USER_STORAGE_KEY)
}

// 命名规范：useXxxStore，仓库ID唯一（第一个参数）
export const useUserStore = defineStore('user', {
    // 1. 定义原始状态：必须是返回对象的函数（避免跨实例状态共享）
    state: () => loadPersistedUser(),

    // 2. 派生状态（getters）：类似 Vue 的 computed，缓存结果，依赖 state 变化更新
    getters: {
        // 基础用法：判断是否登录
        isLogin: (state) => !!state.token,

        // 访问其他 getters（通过 this，需用函数表达式）
        userInfoDesc() {
            return `${this.username}（${this.isLogin ? '已登录' : '未登录'}）`
        },

        // 带参数的派生状态（返回函数实现）
        hasPermission: (state) => (perm) => state.permissions.includes(perm)
    },

    // 3. 状态修改（actions）：支持同步/异步，直接修改 state，替代 Vuex 的 mutations + actions
    actions: {
        // 同步修改状态：登录赋值
        login(userData) {
            // 直接通过 this 访问并修改 state 中的属性
            this.userId = userData.userId || ''
            this.username = userData.username || '游客'
            this.token = userData.token || ''
            this.account = userData.account || ''
            this.email = userData.email || ''
            this.permissions = Array.isArray(userData.permissions) ? userData.permissions : []
            persistUser(this)
        },

        // 异步修改状态：模拟接口请求登出
        async logout(delay = 500) {
            await new Promise((resolve) => setTimeout(resolve, delay)) // 模拟接口延迟
                // 重置状态
            Object.assign(this, getDefaultState())
            clearPersistedUser()
        },

        // 批量修改状态：单独的方法封装
        updatePermissions(newPerms) {
            this.permissions = newPerms
            persistUser(this)
        },

        syncIdentity(profileData = {}) {
            this.userId = profileData.userId || this.userId
            this.username = profileData.nickname || profileData.name || this.username
            this.account = profileData.account || this.account
            this.email = profileData.email || this.email
            persistUser(this)
        }
    }
})
