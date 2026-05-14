import request from '@/utils/request'

export default {
    detail(data) {
        return request({
            url: '/client/userhome/detail',
            method: 'GET',
            data
        })
    }
}
