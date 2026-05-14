import request from '@/utils/request'

export default {
    subscribe(data) {
        return request({
            url: '/client/subscribeuser/subscribe',
            method: 'POST',
            data
        })
    },
    cancel(data) {
        return request({
            url: '/client/subscribeuser/cancel',
            method: 'POST',
            data
        })
    },
    status(data) {
        return request({
            url: '/client/subscribeuser/status',
            method: 'GET',
            data
        })
    },
    callPermission(data) {
        return request({
            url: '/client/subscribeuser/callPermission',
            method: 'GET',
            data
        })
    },
    list(data) {
        return request({
            url: '/client/subscribeuser/list',
            method: 'GET',
            data
        })
    }
}
