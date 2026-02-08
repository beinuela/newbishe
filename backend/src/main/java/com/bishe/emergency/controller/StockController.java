package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.ItemVO;
import com.bishe.emergency.domain.vo.StockVO;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.StockService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Stock controller.
 */
@Tag(name = "Stock")
@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final ItemMapper itemMapper;
    private final SysUserMapper userMapper;

    @Operation(summary = "List stock")
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<PageResult<StockVO>> list(@RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long itemId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockVO> list = stockService.listStock(warehouseId, itemId);
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Inbound stock")
    @PostMapping("/inbound")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Log("Stock inbound")
    public Result<Void> inbound(@RequestBody @Valid StockInboundDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.inbound(dto, user.getId());
        return Result.success();
    }

    @Operation(summary = "List items for stock/request")
    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN', 'REQUESTER')")
    public Result<PageResult<ItemVO>> items(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        boolean requesterOnly = roles.contains("REQUESTER")
                && !roles.contains("WAREHOUSE")
                && !roles.contains("ADMIN");

        PageHelper.startPage(pageNum, pageSize);
        List<ItemVO> list = requesterOnly
                ? itemMapper.findInStock(categoryId, keyword)
                : itemMapper.findAll(categoryId, keyword);
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Release reserved stock")
    @PostMapping("/release")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Log("Release reserved stock")
    public Result<Void> release(@RequestParam Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.release(requestId, user.getId());
        return Result.success();
    }

    @Operation(summary = "Outbound stock by request")
    @PostMapping("/outbound")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Log("Stock outbound")
    public Result<Void> outbound(@RequestBody @Valid StockOutboundDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        stockService.outbound(dto, user.getId());
        return Result.success();
    }
}
