package com.bishe.emergency.controller;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.entity.SysRole;
import com.bishe.emergency.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
@PreAuthorize("hasRole('ADMIN')")
public class SysRoleController {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.success(sysRoleMapper.findAll());
    }

    @PostMapping("/create")
    public Result<SysRole> create(@RequestBody SysRole role) {
        sysRoleMapper.insert(role);
        return Result.success(role);
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysRole role) {
        sysRoleMapper.update(role);
        return Result.success();
    }

    @DeleteMapping("/delete/{code}")
    public Result<Void> delete(@PathVariable String code) {
        int refs = sysRoleMapper.countUsersByCode(code);
        if (refs > 0) {
            throw new BizException(ErrorCode.BIZ_4001, "Role is assigned to users");
        }
        sysRoleMapper.deleteByCode(code);
        return Result.success();
    }
}
