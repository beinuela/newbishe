package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.SysNotification;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SysNotificationMapper {

    @Select("SELECT * FROM sys_notification WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<SysNotification> findByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM sys_notification WHERE user_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Long userId);

    @Insert("INSERT INTO sys_notification (user_id, title, content, type, related_id) VALUES (#{userId}, #{title}, #{content}, #{type}, #{relatedId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(SysNotification notification);

    @Update("UPDATE sys_notification SET is_read = 1 WHERE id = #{id}")
    void markAsRead(@Param("id") Long id);

    @Update("UPDATE sys_notification SET is_read = 1 WHERE user_id = #{userId}")
    void markAllAsRead(@Param("userId") Long userId);

    @Delete("DELETE FROM sys_notification WHERE is_read = 1 AND created_at < DATE_SUB(NOW(), INTERVAL #{retentionDays} DAY)")
    int deleteOldNotifications(@Param("retentionDays") int retentionDays);
}
