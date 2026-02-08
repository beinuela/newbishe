package com.bishe.emergency.event;

import lombok.Getter;

/**
 * 闇€姹傚崟鐘舵€佸彉鏇翠簨浠?
 */
@Getter
public class RequestStatusChangedEvent extends BusinessEvent {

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
     * 鎿嶄綔浜篒D锛堝鎵逛汉鎴栧叾浠栨搷浣滀汉锛?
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
