package com.bishe.emergency.event;

import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Event listener for in-app notifications.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;
    private final SysUserMapper userMapper;

    @Async
    @EventListener
    public void handleRequestStatusChanged(RequestStatusChangedEvent event) {
        String title;
        String content;

        switch (event.getNewStatus()) {
            case "APPROVED":
                title = "需求审批通过";
                content = String.format("您的需求单 #%d 已审批通过，等待分配。", event.getRequestId());
                break;
            case "REJECTED":
                title = "需求审批驳回";
                content = String.format("您的需求单 #%d 未通过审批，请查看意见。", event.getRequestId());
                break;
            case "PICKING":
                title = "需求进入拣货";
                content = String.format("您的需求单 #%d 已进入拣货流程。", event.getRequestId());
                break;
            default:
                return;
        }

        notificationService.sendNotification(
                event.getRequesterId(),
                title,
                content,
                "REQUEST",
                event.getRequestId());
    }

    @Async
    @EventListener
    public void handleAllocationConfirmed(AllocationConfirmedEvent event) {
        notificationService.sendNotification(
                event.getRequesterId(),
                "物资分配完成",
                String.format("您的需求单 #%d 已完成分配，待出库配送。", event.getRequestId()),
                "ALLOCATION",
                event.getRequestId());
    }

    @Async
    @EventListener
    public void handleDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        String title;
        String content;

        switch (event.getNewStatus()) {
            case "STARTED":
                title = "配送已开始";
                content = String.format("您的需求单 #%d 已开始配送。", event.getRequestId());
                break;
            case "DELIVERED":
                title = "物资已送达";
                content = String.format("您的需求单 #%d 已送达，请尽快签收。", event.getRequestId());
                break;
            case "SIGNED":
                title = "签收完成";
                content = String.format("您的需求单 #%d 已完成签收。", event.getRequestId());
                break;
            default:
                return;
        }

        notificationService.sendNotification(
                event.getRequesterId(),
                title,
                content,
                "DELIVERY",
                event.getRequestId());
    }

    @Async
    @EventListener
    public void handleWarningCreated(WarningCreatedEvent event) {
        List<Long> receivers = userMapper.findUserIdsByRoleCodes(List.of("ADMIN", "WAREHOUSE"));
        if (receivers == null || receivers.isEmpty()) {
            return;
        }

        String title;
        switch (event.getWarningType()) {
            case "LOW_STOCK":
                title = "低库存预警";
                break;
            case "EXPIRE_SOON":
                title = "临期预警";
                break;
            case "DEMAND_SURGE":
                title = "需求激增预警";
                break;
            default:
                title = "系统预警";
                break;
        }

        String content = String.format("[Lv%d] %s", event.getWarningLevel(), event.getMessage());

        for (Long uid : receivers) {
            notificationService.sendNotification(uid, title, content, "WARNING", event.getWarningId());
        }
        log.info("Warning notification sent: warningId={}, receivers={}", event.getWarningId(), receivers.size());
    }
}
