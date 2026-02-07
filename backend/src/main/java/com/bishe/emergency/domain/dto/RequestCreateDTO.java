package com.bishe.emergency.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.util.List;

/**
 * 创建需求DTO
 */
@Data
public class RequestCreateDTO {
    @NotNull(message = "地点不能为空")
    private Long requesterLocationId;

    @NotNull(message = "优先级不能为空")
    @Min(value = 1, message = "优先级范围1-3")
    @Max(value = 3, message = "优先级范围1-3")
    private Integer priority;

    private String note;

    @NotEmpty(message = "物资明细不能为空")
    private List<RequestItemDTO> items;

    @Data
    public static class RequestItemDTO {
        @NotNull(message = "物资ID不能为空")
        private Long itemId;

        @NotNull(message = "数量不能为空")
        @Min(value = 1, message = "数量必须大于0")
        private Integer qtyRequested;
    }
}
