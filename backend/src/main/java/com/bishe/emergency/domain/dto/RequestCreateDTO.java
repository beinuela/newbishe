package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Request create DTO.
 */
@Data
@Schema(description = "RequestCreateDTO")
public class RequestCreateDTO {

    @Schema(description = "Requester location ID")
    @NotNull(message = "requesterLocationId cannot be null")
    private Long requesterLocationId;

    @Schema(description = "Priority: 1 high, 2 medium, 3 low")
    @NotNull(message = "priority cannot be null")
    @Min(value = 1, message = "priority must be between 1 and 3")
    @Max(value = 3, message = "priority must be between 1 and 3")
    private Integer priority;

    @Schema(description = "Request note")
    private String note;

    @Schema(description = "Request item list")
    @NotEmpty(message = "items cannot be empty")
    private List<RequestItemDTO> items;

    @Data
    @Schema(description = "Request item DTO")
    public static class RequestItemDTO {

        @Schema(description = "Item ID")
        @NotNull(message = "itemId cannot be null")
        private Long itemId;

        @Schema(description = "Requested quantity")
        @NotNull(message = "qtyRequested cannot be null")
        @Min(value = 1, message = "qtyRequested must be greater than 0")
        private Integer qtyRequested;
    }
}
