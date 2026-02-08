package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.ChangePasswordDTO;
import com.bishe.emergency.domain.dto.LoginDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.LoginVO;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * Authentication controller.
 */
@Tag(name = "Auth")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "Login")
    @PostMapping("/auth/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success(vo);
    }

    @Operation(summary = "Get current user")
    @GetMapping("/me")
    public Result<UserVO> me(@AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        UserVO vo = authService.getCurrentUser(user.getId());
        return Result.success(vo);
    }

    @Operation(summary = "Change password")
    @PostMapping("/user/change-password")
    @Log("Change password")
    public Result<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody @Valid ChangePasswordDTO dto) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            return Result.error("400", "Old password is incorrect");
        }

        String newPasswordHash = passwordEncoder.encode(dto.getNewPassword());
        userMapper.updatePassword(user.getId(), newPasswordHash);

        return Result.success(null);
    }
}
