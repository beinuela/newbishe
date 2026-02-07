package com.bishe.emergency.event;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 业务事件基类
 */
@Getter
public abstract class BusinessEvent {

    /**
     * 事件类型
     */
    private final String eventType;

    /**
     * 关联业务ID
     */
    private final Long relatedId;

    /**
     * 事件发生时间
     */
    private final LocalDateTime occurredAt;

    protected BusinessEvent(String eventType, Long relatedId) {
        this.eventType = eventType;
        this.relatedId = relatedId;
        this.occurredAt = LocalDateTime.now();
    }
}
