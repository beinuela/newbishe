package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.SysNotification;
import com.bishe.emergency.service.NotificationService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Notifications")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "List notifications")
    @GetMapping
    public Result<PageResult<SysNotification>> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysNotification> list = notificationService.getMyNotifications();
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Get unread count")
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> unreadCount() {
        return Result.success(Map.of("count", notificationService.getUnreadCount()));
    }

    @Operation(summary = "Mark notification as read")
    @PutMapping("/{id}/read")
    @Log("Mark notification read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @Operation(summary = "Mark all notifications as read")
    @PutMapping("/read-all")
    @Log("Mark all notifications read")
    public Result<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return Result.success();
    }
}
