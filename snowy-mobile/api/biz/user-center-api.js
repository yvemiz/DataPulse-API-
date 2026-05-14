import request from '@/utils/request'
import fileUpload from '@/utils/file-upload'

export default {
    // 上传头像
    updateAvatar(param) {
        return fileUpload({
            url: '/client/userCenter/updateAvatar',
            file: param.file,
            filePath: param.filePath,
            name: 'file'
        })
    },
    getUserProfile(data) {
        return request({
            url: '/client/usercenter/profile',
            method: 'GET',
            data
        })
    },
    updateUserProfile(data) {
        return request({
            url: '/client/usercenter/profile/update',
            method: 'POST',
            data
        })
    },
    getUserCenterStat(data) {
        return request({
            url: '/client/usercenter/stat',
            method: 'GET',
            data
        })
    },
    getMyApiList(data) {
        return request({
            url: '/client/usercenter/myApi/list',
            method: 'GET',
            data
        })
    },
    getMyApiDetail(data) {
        return request({
            url: '/client/usercenter/myApi/detail',
            method: 'GET',
            data
        })
    },
    getMyPostList(data) {
        return request({
            url: '/client/usercenter/myPost/list',
            method: 'GET',
            data
        })
    },
    getMyPostDetail(data) {
        return request({
            url: '/client/usercenter/myPost/detail',
            method: 'GET',
            data
        })
    },
    getMySubscribeList(data) {
        return request({
            url: '/client/usercenter/mySubscribe/list',
            method: 'GET',
            data
        })
    },
    getMyCommentList(data) {
        return request({
            url: '/client/usercenter/myComment/list',
            method: 'GET',
            data
        })
    },
    updateMyApi(data) {
        return request({
            url: '/client/usercenter/myApi/update',
            method: 'POST',
            data
        })
    },
    onlineMyApi(data) {
        return request({
            url: '/client/usercenter/myApi/online',
            method: 'POST',
            data
        })
    },
    offlineMyApi(data) {
        return request({
            url: '/client/usercenter/myApi/offline',
            method: 'POST',
            data
        })
    },
    resubmitMyApi(data) {
        return request({
            url: '/client/usercenter/myApi/resubmit',
            method: 'POST',
            data
        })
    },
    updateMyPost(data) {
        return request({
            url: '/client/usercenter/myPost/update',
            method: 'POST',
            data
        })
    },
    onlineMyPost(data) {
        return request({
            url: '/client/usercenter/myPost/online',
            method: 'POST',
            data
        })
    },
    offlineMyPost(data) {
        return request({
            url: '/client/usercenter/myPost/offline',
            method: 'POST',
            data
        })
    },
    resubmitMyPost(data) {
        return request({
            url: '/client/usercenter/myPost/resubmit',
            method: 'POST',
            data
        })
    }
}
