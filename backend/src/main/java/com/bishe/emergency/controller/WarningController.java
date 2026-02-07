package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.WarningService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Warning controller
 */
@RestController
@RequestMapping("/api/warnings")
@RequiredArgsConstructor
public class WarningController {

    private final WarningService warningService;
    private final SysUserMapper userMapper;

    /**
     * List warnings
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<WarningVO>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        List<WarningVO> list = warningService.list(status, type);
        return Result.success(list);
    }

    /**
     * Resolve warning
     */
    @Log("Resolve warning")
    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<Void> resolve(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        warningService.resolve(id, user.getId());
        return Result.success();
    }

    /**
     * Detect low stock
     */
    @Log("Detect low stock")
    @PostMapping("/detect-low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> detectLowStock() {
        warningService.detectLowStock();
        return Result.success();
    }

    /**
     * Detect expiring stock
     */
    @Log("Detect expiring stock")
    @PostMapping("/detect-expiring")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> detectExpiring() {
        warningService.detectExpiring();
        return Result.success();
    }
}