package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 鍒嗛厤纭浜嬩欢
 */
@Getter
public class AllocationConfirmedEvent extends BusinessEvent {

    /**
     * 闇€姹傚崟ID
     */
    private final Long requestId;

    /**
     * 鐢宠浜篒D
     */
    private final Long requesterId;

    /**
     * 鍒嗛厤ID
     */
    private final Long allocationId;

    /**
     * 纭浜篒D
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
