package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 分配确认事件
 */
@Getter
public class AllocationConfirmedEvent extends BusinessEvent {

    /**
     * 需求单ID
     */
    private final Long requestId;

    /**
     * 申请人ID
     */
    private final Long requesterId;

    /**
     * 分配ID
     */
    private final Long allocationId;

    /**
     * 确认人ID
     */
    private final Long operatorId;

    public AllocationConfirmedEvent(Long requestId, Long requesterId, Long allocationId, Long operatorId) {
        super("ALLOCATION_CONFIRMED", allocationId);
        this.requestId = requestId;
        this.requesterId = requesterId;
        this.allocationId = allocationId;
        this.operatorId = operatorId;
    }
}
