package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 配送状态变更事件
 */
@Getter
public class DeliveryStatusChangedEvent extends BusinessEvent {

    /**
     * 配送任务ID
     */
    private final Long taskId;

    /**
     * 需求单ID
     */
    private final Long requestId;

    /**
     * 申请人ID
     */
    private final Long requesterId;

    /**
     * 旧状态
     */
    private final String oldStatus;

    /**
     * 新状态
     */
    private final String newStatus;

    /**
     * 操作人ID
     */
    private final Long operatorId;

    public DeliveryStatusChangedEvent(Long taskId, Long requestId, Long requesterId,
            String oldStatus, String newStatus, Long operatorId) {
        super("DELIVERY_STATUS_CHANGED", taskId);
        this.taskId = taskId;
        this.requestId = requestId;
        this.requesterId = requesterId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.operatorId = operatorId;
    }
}
