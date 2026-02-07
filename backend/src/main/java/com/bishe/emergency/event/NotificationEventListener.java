package com.bishe.emergency.event;

import com.bishe.emergency.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 通知事件监听器
 * 监听业务事件并发送相应通知
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    /**
     * 监听需求单状态变更事件
     */
    @Async
    @EventListener
    public void handleRequestStatusChanged(RequestStatusChangedEvent event) {
        log.info("处理需求单状态变更事件: requestId={}, {} -> {}",
                event.getRequestId(), event.getOldStatus(), event.getNewStatus());

        String title;
        String content;
        String type = "REQUEST";

        switch (event.getNewStatus()) {
            case "APPROVED":
                title = "需求审批通过";
                content = String.format("您的需求单 #%d 已审批通过，即将进入分配流程", event.getRequestId());
                break;
            case "REJECTED":
                title = "需求审批拒绝";
                content = String.format("您的需求单 #%d 未通过审批，请查看审批意见", event.getRequestId());
                break;
            case "PICKING":
                title = "物资拣货中";
                content = String.format("您的需求单 #%d 正在拣货，请耐心等待", event.getRequestId());
                break;
            default:
                // 其他状态变更暂不发送通知
                return;
        }

        notificationService.sendNotification(
                event.getRequesterId(),
                title,
                content,
                type,
                event.getRequestId());
    }

    /**
     * 监听分配确认事件
     */
    @Async
    @EventListener
    public void handleAllocationConfirmed(AllocationConfirmedEvent event) {
        log.info("处理分配确认事件: requestId={}, allocationId={}",
                event.getRequestId(), event.getAllocationId());

        notificationService.sendNotification(
                event.getRequesterId(),
                "物资分配成功",
                String.format("您的需求单 #%d 已完成物资分配，即将开始配送", event.getRequestId()),
                "ALLOCATION",
                event.getRequestId());
    }

    /**
     * 监听配送状态变更事件
     */
    @Async
    @EventListener
    public void handleDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        log.info("处理配送状态变更事件: taskId={}, requestId={}, {} -> {}",
                event.getTaskId(), event.getRequestId(), event.getOldStatus(), event.getNewStatus());

        String title;
        String content;
        String type = "DELIVERY";

        switch (event.getNewStatus()) {
            case "STARTED":
                title = "配送已开始";
                content = String.format("您的需求单 #%d 的物资已开始配送，请注意查收", event.getRequestId());
                break;
            case "DELIVERED":
                title = "物资已送达";
                content = String.format("您的需求单 #%d 的物资已送达，请尽快签收", event.getRequestId());
                break;
            case "SIGNED":
                title = "签收完成";
                content = String.format("您的需求单 #%d 已签收完成，感谢使用！", event.getRequestId());
                break;
            default:
                // 其他状态变更暂不发送通知
                return;
        }

        notificationService.sendNotification(
                event.getRequesterId(),
                title,
                content,
                type,
                event.getRequestId());
    }
}
