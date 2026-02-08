package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.ItemVO;
import com.bishe.emergency.domain.vo.StockVO;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存控制器
 */
@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final ItemMapper itemMapper;
    private final SysUserMapper userMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<List<StockVO>> list(@RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long itemId) {
        List<StockVO> list = stockService.listStock(warehouseId, itemId);
        return Result.success(list);
    }

    @PostMapping("/inbound")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<Void> inbound(@RequestBody @Valid StockInboundDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.inbound(dto, user.getId());
        return Result.success();
    }

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN', 'REQUESTER')")
    public Result<List<ItemVO>> items(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        boolean requesterOnly = roles.contains("REQUESTER")
                && !roles.contains("WAREHOUSE")
                && !roles.contains("ADMIN");
        List<ItemVO> list = requesterOnly
                ? itemMapper.findInStock(categoryId, keyword)
                : itemMapper.findAll(categoryId, keyword);
        return Result.success(list);
    }

    /**
     * 释放预占库存
     */
    @PostMapping("/release")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<Void> release(@RequestParam Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.release(requestId, user.getId());
        return Result.success();
    }

    /**
     * 出库（按需求单批量）
     */
    @PostMapping("/outbound")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<Void> outbound(@RequestBody @Valid StockOutboundDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.outbound(dto, user.getId());
        return Result.success();
    }
}
