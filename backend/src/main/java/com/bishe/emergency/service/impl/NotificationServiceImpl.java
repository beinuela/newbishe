package com.bishe.emergency.service.impl;

import com.bishe.emergency.domain.entity.SysNotification;
import com.bishe.emergency.mapper.SysNotificationMapper;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SysNotificationMapper notificationMapper;
    private final SysUserMapper userMapper;

    private Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userMapper.findByUsername(username).getId();
    }

    @Override
    public List<SysNotification> getMyNotifications() {
        return notificationMapper.findByUserId(getCurrentUserId());
    }

    @Override
    public int getUnreadCount() {
        return notificationMapper.countUnread(getCurrentUserId());
    }

    @Override
    public void markAsRead(Long id) {
        notificationMapper.markAsRead(id);
    }

    @Override
    public void markAllAsRead() {
        notificationMapper.markAllAsRead(getCurrentUserId());
    }

    @Override
    public void sendNotification(Long userId, String title, String content, String type, Long relatedId) {
        SysNotification notification = new SysNotification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notification.setIsRead(false);
        notificationMapper.insert(notification);
    }
}
