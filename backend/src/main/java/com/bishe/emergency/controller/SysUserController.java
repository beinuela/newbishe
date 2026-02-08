package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.UserDTO;
import com.bishe.emergency.domain.vo.UserVO;
import com.bishe.emergency.service.SysUserService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * User management controller.
 */
@Tag(name = "Admin Users")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SysUserController {

    private final SysUserService userService;

    @Operation(summary = "List users")
    @GetMapping
    public Result<PageResult<UserVO>> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<UserVO> list = userService.getAllUsers();
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Get user detail")
    @GetMapping("/{id}")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @Operation(summary = "Create user")
    @PostMapping
    @Log("Create user")
    public Result<Void> create(@RequestBody @Valid UserDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    @Operation(summary = "Update user")
    @PutMapping
    @Log("Update user")
    public Result<Void> update(@RequestBody @Valid UserDTO dto) {
        userService.updateUser(dto);
        return Result.success();
    }

    @Operation(summary = "Disable user")
    @DeleteMapping("/{id}")
    @Log("Disable user")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "Update user status")
    @PutMapping("/{id}/status/{status}")
    @Log("Update user status")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "List role options")
    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.success(userService.getAllRoles());
    }
}
