import store from '@/store'
import config from '@/config'
// #ifdef H5
import { pathAddRedirectUrl } from '@/utils/common'
// #endif
const TokenKey = 'App-Token'
export function getToken() {
    return uni.getStorageSync(TokenKey)
}
export function setToken(token) {
    return uni.setStorageSync(TokenKey, token)
}
export function removeToken() {
    return uni.removeStorageSync(TokenKey)
}
// 页面跳转 校验权限
export function checkPermission(path) {
    if (!getToken()) {
        // 没有token
        if (config.NO_TOKEN_WHITE_LIST.includes(path)) {
            return true
        } else {
            uni.$snowy.modal.alert("页面【" + path + "】需要进行登录，才能进行访问！")
                // #ifdef H5
            uni.$snowy.tab.reLaunch(pathAddRedirectUrl(config.NO_TOKEN_BACK_URL, path))
                // #endif
                // #ifndef H5
            uni.$snowy.tab.reLaunch(config.NO_TOKEN_BACK_URL)
                // #endif
            return false
        }
    } else {
        // 有token
        if (config.NO_TOKEN_WHITE_LIST.includes(path) || config.HAS_TOKEN_WHITE_LIST.includes(path)) {
            // 有token访问登录页面
            if (config.NO_TOKEN_BACK_URL === path || '/' === path) {
                uni.$snowy.tab.reLaunch(config.HAS_TOKEN_BACK_URL)
                return false
            }
            return true
        } else {
            // 如果不在白名单中且已登录，暂时允许访问，或者您可以根据需要添加更复杂的逻辑
            return true
        }
    }
}