package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 閰嶉€佺姸鎬佸彉鏇翠簨浠?
 */
@Getter
public class DeliveryStatusChangedEvent extends BusinessEvent {

    /**
     * 閰嶉€佷换鍔D
     */
    private final Long taskId;

    /**
     * 闇€姹傚崟ID
     */
    private final Long requestId;

    /**
     * 鐢宠浜篒D
     */
    private final Long requesterId;

    /**
     * 鏃х姸鎬?
     */
    private final String oldStatus;

    /**
     * 鏂扮姸鎬?
     */
    private final String newStatus;

    /**
     * 鎿嶄綔浜篒D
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
