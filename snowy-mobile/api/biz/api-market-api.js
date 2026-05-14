import request from '@/utils/request'

export default {
    // 获取分类列表
    categoryList(data) {
        return request({
            url: '/client/categoryclient/list',
            method: 'GET',
            data: data
        })
    },
    // 获取API列表
    apiList(data) {
        return request({
            url: '/client/metadatauser/list',
            method: 'GET',
            data: data
        })
    },
    // 获取API详情
    apiDetail(data) {
        return request({
            url: '/client/metadatauser/detail',
            method: 'GET',
            data: data
        })
    },
    // 搜索API
    apiSearch(data) {
        return request({
            url: '/client/metadatauser/search',
            method: 'GET',
            data: data
        })
    },
    // 获取推荐API
    apiRecommend(data) {
        return request({
            url: '/client/metadatauser/recommend',
            method: 'GET',
            data: data
        })
    },
    // 创建并提交API
    apiCreateAndSubmit(data) {
        return request({
            url: '/client/publishuser/createAndSubmit',
            method: 'POST',
            data: data
        })
    },
    // 获取API评论
    apiComment(data) {
        return request({
            url: '/client/commentuser/list',
            method: 'GET',
            data: data
        })
    },
    // 新增API评论
    apiCommentAdd(data) {
        return request({
            url: '/client/commentuser/add',
            method: 'POST',
            data: data
        })
    },
    // 点赞API评论
    apiCommentLike(data) {
        return request({
            url: '/client/commentuser/like',
            method: 'POST',
            data: data
        })
    }
}
