import request from '../utils/request'

export function login(data) {
    return request.post('/auth/login', data)
}

export function getMe() {
    return request.get('/me')
}

export function changePassword(data) {
    return request.post('/user/change-password', data)
}
