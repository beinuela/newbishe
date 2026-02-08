package com.bishe.emergency.event;

import lombok.Getter;

/**
 * Warning created event.
 */
@Getter
public class WarningCreatedEvent extends BusinessEvent {

    private final Long warningId;
    private final String warningType;
    private final Integer warningLevel;
    private final String message;
    private final Long warehouseId;
    private final Long itemId;

    public WarningCreatedEvent(Long warningId,
            String warningType,
            Integer warningLevel,
            String message,
            Long warehouseId,
            Long itemId) {
        super("WARNING_CREATED", warningId);
        this.warningId = warningId;
        this.warningType = warningType;
        this.warningLevel = warningLevel;
        this.message = message;
        this.warehouseId = warehouseId;
        this.itemId = itemId;
    }
}
