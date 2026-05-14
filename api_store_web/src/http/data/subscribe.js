import axios from "../axios";

export const subscribeApi = (data) => {
    return axios({
        url: '/client/subscribeuser/subscribe',
        method: 'post',
        data
    })
}

export const cancelSubscribeApi = (data) => {
    return axios({
        url: '/client/subscribeuser/cancel',
        method: 'post',
        data
    })
}

export const getSubscribeStatus = (data) => {
    return axios({
        url: '/client/subscribeuser/status',
        method: 'get',
        params: data
    })
}

export const getSubscribeList = (data) => {
    return axios({
        url: '/client/subscribeuser/list',
        method: 'get',
        params: data
    })
}

export default {
    subscribeApi,
    cancelSubscribeApi,
    getSubscribeStatus,
    getSubscribeList
}
