import axios from "../axios";

export const loginApi = (data) => {
    return axios({
        url: '/auth/c/doLogin',
        method: 'post',
        data: data

    })
}
export const registerApi = (data) => {
    return axios({
        url: '/auth/c/register',
        method: 'post',
        data: data

    })
}
export const getPicCaptcha = (data) => {
    return axios({
        url: '/auth/c/getPicCaptcha',
        method: 'get',
        params: data

    })
}

export const logoutApi = () => {
    return axios({
        url: '/auth/c/doLogout',
        method: 'get'
    })
}

export default { loginApi, registerApi, getPicCaptcha, logoutApi }
