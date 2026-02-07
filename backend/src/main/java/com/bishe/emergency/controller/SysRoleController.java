package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.entity.SysRole;
import com.bishe.emergency.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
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
        sysRoleMapper.deleteByCode(code);
        return Result.success();
    }
}
