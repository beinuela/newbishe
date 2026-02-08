package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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
 * 鍒嗛厤鎺у埗鍣?
 */
@Tag(name = "AllocationController")
@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;
    private final SysUserMapper userMapper;

    @Log("鎵ц鏅鸿兘鍒嗛厤")
    @Operation(summary = "allocate")
    @PostMapping("/requests/{requestId}/allocate")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public Result<AllocationVO> allocate(@PathVariable Long requestId) {
        AllocationVO vo = allocationService.allocate(requestId);
        return Result.success(vo);
    }

    @Log("纭鍒嗛厤")
    @Operation(summary = "confirm")
    @PostMapping("/requests/{requestId}/confirm")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public Result<Void> confirm(@PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        allocationService.confirm(requestId, user.getId());
        return Result.success();
    }

    @Operation(summary = "getByRequest")
    @GetMapping("/requests/{requestId}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN', 'AUDITOR')")
    public Result<AllocationVO> getByRequest(@PathVariable Long requestId) {
        AllocationVO vo = allocationService.getByRequestId(requestId);
        return Result.success(vo);
    }
}



