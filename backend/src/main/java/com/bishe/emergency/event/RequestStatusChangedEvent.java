package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 需求单状态变更事件
 */
@Getter
public class RequestStatusChangedEvent extends BusinessEvent {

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
     * 操作人ID（审批人或其他操作人）
     */
    private final Long operatorId;

    public RequestStatusChangedEvent(Long requestId, Long requesterId, String oldStatus,
            String newStatus, Long operatorId) {
        super("REQUEST_STATUS_CHANGED", requestId);
        this.requestId = requestId;
        this.requesterId = requesterId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.operatorId = operatorId;
    }
}
