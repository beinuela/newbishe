package com.bishe.emergency.event;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 涓氬姟浜嬩欢鍩虹被
 */
@Getter
public abstract class BusinessEvent {

    /**
     * 浜嬩欢绫诲瀷
     */
    private final String eventType;

    /**
     * 鍏宠仈涓氬姟ID
     */
    private final Long relatedId;

    /**
     * 浜嬩欢鍙戠敓鏃堕棿
     */
    private final LocalDateTime occurredAt;

    protected BusinessEvent(String eventType, Long relatedId) {
        this.eventType = eventType;
        this.relatedId = relatedId;
        this.occurredAt = LocalDateTime.now();
    }
}
