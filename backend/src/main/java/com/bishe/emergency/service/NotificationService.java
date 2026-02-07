package com.bishe.emergency.service;

import com.bishe.emergency.domain.entity.SysNotification;
import java.util.List;

public interface NotificationService {
    List<SysNotification> getMyNotifications(int limit);

    int getUnreadCount();

    void markAsRead(Long id);

    void markAllAsRead();

    void sendNotification(Long userId, String title, String content, String type, Long relatedId);
}
