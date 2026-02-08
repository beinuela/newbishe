import request from '../utils/request'

// 获取通知列表
export const getNotifications = (pageNum = 1, pageSize = 10) => {
    return request.get('/notifications', { params: { pageNum, pageSize } })
}

// 获取未读数量
export const getUnreadCount = () => {
    return request.get('/notifications/unread-count')
}

// 标记为已读
export const markAsRead = (id) => {
    return request.put(`/notifications/${id}/read`)
}

// 全部标记为已读
export const markAllAsRead = () => {
    return request.put('/notifications/read-all')
}
