import axios from "../axios";
export const ApiForumCategoryList = (data) => {
    return axios({
        url: '/client/forumcategoryuser/list',
        method: 'get',
        params: data
    })
}
export const forumList = (data) => {
    return axios({
        url: '/client/forumpostuser/list',
        method: 'get',
        params: data
    })
}
export const forumDetail = (data) => {
    return axios({
        url: '/client/forumpostuser/detail',
        method: 'get',
        params: data
    })
}

export const forumPostLike = (data) => {
    return axios({
        url: '/client/forumpostuser/like',
        method: 'post',
        data: data
    })
}
export const forumCommentList = (data) => {
    return axios({
        url: '/client/forumcommentuser/list',
        method: 'get',
        params: data
    })
}

export const forumCommentAdd = (data) => {
    return axios({
        url: '/client/forumcommentuser/add',
        method: 'post',
        data: data
    })
}

export const forumCommentLike = (data) => {
    return axios({
        url: '/client/forumcommentuser/like',
        method: 'post',
        data: data
    })
}

export const forumSearch = (data) => {
    return axios({
        url: '/client/forumpostuser/search',
        method: 'get',
        params: data
    })
}

export const forumCreateAndSubmit = (data) => {
    return axios({
        url: '/client/forumpostuser/createAndSubmit',
        method: 'post',
        data: data
    })
}
