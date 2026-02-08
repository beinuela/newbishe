package com.bishe.emergency.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Login DTO.
 */
@Data
@Schema(description = "LoginDTO")
public class LoginDTO {

    @Schema(description = "Username")
    @NotBlank(message = "username cannot be blank")
    private String username;

    @Schema(description = "Password")
    @NotBlank(message = "password cannot be blank")
    private String password;
}
