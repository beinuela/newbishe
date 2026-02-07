package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.AllocationVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.AllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * 分配控制器
 */
@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;
    private final SysUserMapper userMapper;

    @Log("执行智能分配")
    @PostMapping("/requests/{requestId}/allocate")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public Result<AllocationVO> allocate(@PathVariable Long requestId) {
        AllocationVO vo = allocationService.allocate(requestId);
        return Result.success(vo);
    }

    @Log("确认分配")
    @PostMapping("/requests/{requestId}/confirm")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public Result<Void> confirm(@PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        allocationService.confirm(requestId, user.getId());
        return Result.success();
    }

    @GetMapping("/requests/{requestId}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN', 'AUDITOR')")
    public Result<AllocationVO> getByRequest(@PathVariable Long requestId) {
        AllocationVO vo = allocationService.getByRequestId(requestId);
        return Result.success(vo);
    }
}
