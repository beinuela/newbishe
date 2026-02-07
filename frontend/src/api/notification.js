import axios from 'axios'

// 获取通知列表
export const getNotifications = (limit = 20) => {
    return axios.get('/api/notifications', { params: { limit } })
}

// 获取未读数量
export const getUnreadCount = () => {
    return axios.get('/api/notifications/unread-count')
}

// 标记为已读
export const markAsRead = (id) => {
    return axios.put(`/api/notifications/${id}/read`)
}

// 全部标记为已读
export const markAllAsRead = () => {
    return axios.put('/api/notifications/read-all')
}
