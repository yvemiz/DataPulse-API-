import request from '@/utils/request'
export default {
    // C端账号密码登录
    login(data) {
        return request({
            url: '/auth/c/doLogin',
            method: 'POST',
            data: data,
            isToken: false
        })
    },
    register(data) {
        return request({
            url: '/auth/c/register',
            method: 'POST',
            data: data,
            isToken: false
        })
    },
    // 获取用户信息
    getLoginUser() {
        return request({
            url: '/auth/c/getLoginUser',
            method: 'GET'
        })
    },
    // 退出方法
    logout() {
        return request({
            url: '/auth/c/doLogout',
            method: 'GET'
        })
    },
    // 获取验证码
    getPicCaptcha() {
        return request({
            url: '/auth/c/getPicCaptcha',
            method: 'GET',
            isToken: false
        })
    }
}
