import request from '../utils/request'

export function getUserList(pageNum = 1, pageSize = 10) {
    return request.get('/admin/users', { params: { pageNum, pageSize } })
}

export function getUserDetail(id) {
    return request.get(`/admin/users/${id}`)
}

export function createUser(data) {
    return request.post('/admin/users', data)
}

export function updateUser(data) {
    return request.put('/admin/users', data)
}

export function deleteUser(id) {
    return request.delete(`/admin/users/${id}`)
}

export function updateUserStatus(id, status) {
    return request.put(`/admin/users/${id}/status/${status}`)
}

export function getRoles() {
    return request.get('/admin/users/roles')
}
