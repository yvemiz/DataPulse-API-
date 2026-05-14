import request from '@/utils/request'

export default {
    forumCategoryList(data) {
        return request({
            url: '/client/forumcategoryuser/list',
            method: 'GET',
            data
        })
    },
    forumList(data) {
        return request({
            url: '/client/forumpostuser/list',
            method: 'GET',
            data
        })
    },
    forumDetail(data) {
        return request({
            url: '/client/forumpostuser/detail',
            method: 'GET',
            data
        })
    },
    forumPostLike(data) {
        return request({
            url: '/client/forumpostuser/like',
            method: 'POST',
            data
        })
    },
    forumCommentList(data) {
        return request({
            url: '/client/forumcommentuser/list',
            method: 'GET',
            data
        })
    },
    forumCommentAdd(data) {
        return request({
            url: '/client/forumcommentuser/add',
            method: 'POST',
            data
        })
    },
    forumCommentLike(data) {
        return request({
            url: '/client/forumcommentuser/like',
            method: 'POST',
            data
        })
    },
    forumSearch(data) {
        return request({
            url: '/client/forumpostuser/search',
            method: 'GET',
            data
        })
    },
    forumCreateAndSubmit(data) {
        return request({
            url: '/client/forumpostuser/createAndSubmit',
            method: 'POST',
            data
        })
    }
}
