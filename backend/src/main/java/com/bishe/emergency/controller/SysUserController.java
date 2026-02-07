package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.dto.UserDTO;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.bishe.emergency.common.annotation.Log;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SysUserController {

    private final SysUserService userService;

    @GetMapping
    public Result<List<UserVO>> list() {
        return Result.success(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @Log("新增用户")
    public Result<Void> create(@RequestBody @Valid UserDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    @PutMapping
    @Log("修改用户")
    public Result<Void> update(@RequestBody @Valid UserDTO dto) {
        userService.updateUser(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log("删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/{id}/status/{status}")
    @Log("更新用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.success(userService.getAllRoles());
    }
}
