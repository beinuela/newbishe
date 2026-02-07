package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.dto.ChangePasswordDTO;
import com.bishe.emergency.domain.dto.LoginDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.LoginVO;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/auth/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success(vo);
    }

    @GetMapping("/me")
    public Result<UserVO> me(@AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        UserVO vo = authService.getCurrentUser(user.getId());
        return Result.success(vo);
    }

    @PostMapping("/user/change-password")
    public Result<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody @Valid ChangePasswordDTO dto) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());

        // 验证原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            return Result.error("400", "原密码错误");
        }

        // 更新密码
        String newPasswordHash = passwordEncoder.encode(dto.getNewPassword());
        userMapper.updatePassword(user.getId(), newPasswordHash);

        return Result.success(null);
    }
}
