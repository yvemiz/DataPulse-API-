import axios from "../axios";

export const sortPage = (data) => {
    return axios({
        url: '/client/categoryclient/list',
        method: 'get',
        params: data
    })
}
export const ApiList = (data) => {
    return axios({
        url: '/client/metadatauser/list',
        method: 'get',
        params: data
    })
}
export const ApiDetail = (data) => {
    return axios({
        url: '/client/metadatauser/detail',
        method: 'get',
        params: data
    })
}
export const ApiSearch = (data) => {
    return axios({
        url: '/client/metadatauser/search',
        method: 'get',
        params: data
    })
}

export const ApiRecommend = () => {
    return axios({
        url: '/client/metadatauser/recommend',
        method: 'get'
    })
}

export const ApiCreateAndSubmit = (data) => {
    return axios({
        url: '/client/publishuser/createAndSubmit',
        method: 'post',
        data: data
    })
}

export const ApiComment = (data) => {
    return axios({
        url: '/client/commentuser/list',
        method: 'get',
        params: data
    })
}

export const ApiCommentAdd = (data) => {
    return axios({
        url: '/client/commentuser/add',
        method: 'post',
        data: data
    })
}

export const ApiCommentLike = (data) => {
    return axios({
        url: '/client/commentuser/like',
        method: 'post',
        data: data
    })
}
