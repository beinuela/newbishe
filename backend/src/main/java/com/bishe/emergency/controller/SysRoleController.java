package com.bishe.emergency.controller;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.SysRole;
import com.bishe.emergency.mapper.SysRoleMapper;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin Roles")
@RestController
@RequestMapping("/api/admin/roles")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleMapper sysRoleMapper;

    @Operation(summary = "List roles")
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.findAll();
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Create role")
    @PostMapping("/create")
    @Log("Create role")
    public Result<SysRole> create(@RequestBody SysRole role) {
        sysRoleMapper.insert(role);
        return Result.success(role);
    }

    @Operation(summary = "Update role")
    @PutMapping("/update")
    @Log("Update role")
    public Result<Void> update(@RequestBody SysRole role) {
        sysRoleMapper.update(role);
        return Result.success();
    }

    @Operation(summary = "Delete role")
    @DeleteMapping("/delete/{code}")
    @Log("Delete role")
    public Result<Void> delete(@PathVariable String code) {
        int refs = sysRoleMapper.countUsersByCode(code);
        if (refs > 0) {
            throw new BizException(ErrorCode.BIZ_4001, "Role is assigned to users");
        }
        sysRoleMapper.deleteByCode(code);
        return Result.success();
    }
}
