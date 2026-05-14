import request from '@/utils/request'
export default {
    // 编辑个人信息
    userUpdateUserInfo(data) {
        return request({
            url: '/sys/userCenter/updateUserInfo',
            method: 'POST',
            data: data
        })
    },
    // 修改用户密码
    userUpdatePassword(data) {
        return request({
            url: '/sys/userCenter/updatePassword',
            method: 'POST',
            data: data
        })
    },
    // 获取登录用户的站内信分页
    userLoginUnreadMessagePage(data) {
        return request({
            url: '/sys/userCenter/loginUnreadMessagePage',
            method: 'GET',
            data: data
        })
    },
    // 读取登录用户站内信详情
    userLoginUnreadMessageDetail(data) {
        return request({
            url: '/sys/userCenter/loginUnreadMessageDetail',
            method: 'GET',
            data: data
        })
    }
}