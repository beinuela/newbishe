package com.bishe.emergency.controller;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.DeliveryCreateDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.CourierRecommendVO;
import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.DeliveryService;
import com.bishe.emergency.service.StatisticsService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Delivery controller.
 */
@Slf4j
@Tag(name = "Delivery")
@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final StatisticsService statisticsService;
    private final SysUserMapper userMapper;

    @Operation(summary = "Create delivery task")
    @Log("Create delivery task")
    @PostMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<Long> create(
            @RequestParam(value = "requestId", required = false) Long requestId,
            @RequestBody(required = false) @Validated DeliveryCreateDTO body) {
        Long rid = requestId != null ? requestId : (body != null ? body.getRequestId() : null);
        if (rid == null) {
            throw new BizException(ErrorCode.BIZ_4004, "requestId is required");
        }
        Long taskId = deliveryService.createFromRequest(rid);
        return Result.success(taskId);
    }

    @Operation(summary = "Recommend couriers")
    @GetMapping("/{id}/recommend-couriers")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<List<CourierRecommendVO>> recommendCouriers(@PathVariable Long id) {
        List<CourierRecommendVO> list = statisticsService.recommendCouriers(id);
        return Result.success(list);
    }

    @Operation(summary = "Assign courier")
    @Log("Assign courier")
    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<Void> assign(@PathVariable Long id, @RequestParam Long courierId) {
        deliveryService.assignCourier(id, courierId);
        return Result.success();
    }

    @Operation(summary = "List delivery tasks")
    @GetMapping
    @PreAuthorize("hasAnyRole('COURIER', 'ADMIN', 'WAREHOUSE')")
    public Result<PageResult<DeliveryTaskVO>> list(@RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());

        Long courierId = null;
        if (userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COURIER"))) {
            courierId = user.getId();
        }

        PageHelper.startPage(pageNum, pageSize);
        List<DeliveryTaskVO> list = deliveryService.list(status, courierId);
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Get delivery task detail")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COURIER', 'ADMIN', 'WAREHOUSE')")
    public Result<DeliveryTaskVO> detail(@PathVariable Long id) {
        DeliveryTaskVO vo = deliveryService.getDetail(id);
        return Result.success(vo);
    }

    @Operation(summary = "Start delivery")
    @Log("Start delivery")
    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('COURIER')")
    public Result<Void> start(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_4005, "Current user not found");
        }
        deliveryService.start(id, user.getId());
        return Result.success();
    }

    @Operation(summary = "Finish delivery")
    @Log("Finish delivery")
    @PostMapping("/{id}/finish")
    @PreAuthorize("hasRole('COURIER')")
    public Result<Void> finish(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        deliveryService.finish(id, user.getId());
        return Result.success();
    }

    @Operation(summary = "Sign delivery")
    @Log("Sign delivery")
    @PostMapping("/{id}/sign")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<Void> sign(@PathVariable Long id,
            @RequestParam(required = false) String signRemark,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        deliveryService.sign(id, signRemark, user.getId());
        return Result.success();
    }

    @Operation(summary = "Sign delivery by request ID")
    @Log("Sign delivery by request")
    @PostMapping("/by-request/{requestId}/sign")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<Void> signByRequestId(@PathVariable Long requestId,
            @RequestParam(required = false) String signRemark,
            @AuthenticationPrincipal UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        deliveryService.signByRequestId(requestId, signRemark, user.getId());
        return Result.success();
    }
}
