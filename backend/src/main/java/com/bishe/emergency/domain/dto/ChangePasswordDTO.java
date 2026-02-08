package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Change password DTO.
 */
@Data
@Schema(description = "ChangePasswordDTO")
public class ChangePasswordDTO {

    @Schema(description = "Old password")
    @NotBlank(message = "oldPassword cannot be blank")
    private String oldPassword;

    @Schema(description = "New password")
    @NotBlank(message = "newPassword cannot be blank")
    @Size(min = 6, max = 20, message = "password length must be between 6 and 20")
    private String newPassword;
}
