package com.bishe.emergency.controller;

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
    public List<SysRole> list() {
        return sysRoleMapper.findAll();
    }

    @PostMapping("/create")
    public SysRole create(@RequestBody SysRole role) {
        sysRoleMapper.insert(role);
        return role;
    }

    @PutMapping("/update")
    public void update(@RequestBody SysRole role) {
        sysRoleMapper.update(role);
    }

    @DeleteMapping("/delete/{code}")
    public void delete(@PathVariable String code) {
        sysRoleMapper.deleteByCode(code);
    }
}
