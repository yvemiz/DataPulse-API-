import axios from "../axios";

export const getUserHomeDetail = (data) => {
    return axios({
        url: '/client/userhome/detail',
        method: 'get',
        params: data
    })
}

export default {
    getUserHomeDetail
}
