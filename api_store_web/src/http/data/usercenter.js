import axios from "../axios";

export const getUserProfile = () => {
    return axios({
        url: '/client/usercenter/profile',
        method: 'get'
    })
}

export const updateUserProfile = (data) => {
    return axios({
        url: '/client/usercenter/profile/update',
        method: 'post',
        data
    })
}

export const updateAvatar = (data) => {
    return axios({
        url: '/client/userCenter/updateAvatar',
        method: 'post',
        headers: { 'Content-Type': 'multipart/form-data' },
        data
    })
}

export const getUserCenterStat = () => {
    return axios({
        url: '/client/usercenter/stat',
        method: 'get'
    })
}

export const getMyApiList = (data) => {
    return axios({
        url: '/client/usercenter/myApi/list',
        method: 'get',
        params: data
    })
}

export const getMyPostList = (data) => {
    return axios({
        url: '/client/usercenter/myPost/list',
        method: 'get',
        params: data
    })
}

export const getMyPostDetail = (data) => {
    return axios({
        url: '/client/usercenter/myPost/detail',
        method: 'get',
        params: data
    })
}

export const getMySubscribeList = (data) => {
    return axios({
        url: '/client/usercenter/mySubscribe/list',
        method: 'get',
        params: data
    })
}

export const getMyCommentList = (data) => {
    return axios({
        url: '/client/usercenter/myComment/list',
        method: 'get',
        params: data
    })
}

export const updateMyApi = (data) => {
    return axios({
        url: '/client/usercenter/myApi/update',
        method: 'post',
        data
    })
}

export const onlineMyApi = (data) => {
    return axios({
        url: '/client/usercenter/myApi/online',
        method: 'post',
        data
    })
}

export const offlineMyApi = (data) => {
    return axios({
        url: '/client/usercenter/myApi/offline',
        method: 'post',
        data
    })
}

export const resubmitMyApi = (data) => {
    return axios({
        url: '/client/usercenter/myApi/resubmit',
        method: 'post',
        data
    })
}

export const updateMyPost = (data) => {
    return axios({
        url: '/client/usercenter/myPost/update',
        method: 'post',
        data
    })
}

export const onlineMyPost = (data) => {
    return axios({
        url: '/client/usercenter/myPost/online',
        method: 'post',
        data
    })
}

export const offlineMyPost = (data) => {
    return axios({
        url: '/client/usercenter/myPost/offline',
        method: 'post',
        data
    })
}

export const resubmitMyPost = (data) => {
    return axios({
        url: '/client/usercenter/myPost/resubmit',
        method: 'post',
        data
    })
}

export default {
    getUserProfile,
    updateUserProfile,
    updateAvatar,
    getUserCenterStat,
    getMyApiList,
    getMyPostList,
    getMyPostDetail,
    getMySubscribeList,
    getMyCommentList,
    updateMyApi,
    onlineMyApi,
    offlineMyApi,
    resubmitMyApi,
    updateMyPost,
    onlineMyPost,
    offlineMyPost,
    resubmitMyPost
}
