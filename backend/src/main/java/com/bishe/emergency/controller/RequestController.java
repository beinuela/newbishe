package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.dto.RequestCreateDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.RequestVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.RequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 需求控制器
 */
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;
    private final SysUserMapper userMapper;

    @Log("创建需求单")
    @PostMapping
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<Long> create(@RequestBody @Valid RequestCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        Long requestId = requestService.createDraft(dto, userId);
        return Result.success(requestId);
    }

    @Log("提交需求单")
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<Void> submit(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        requestService.submit(id, userId);
        return Result.success();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<PageResult<RequestVO>> mine(@RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        PageResult<RequestVO> result = requestService.getMyRequests(userId, status, pageNum, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<RequestVO> detail(@PathVariable Long id) {
        RequestVO vo = requestService.getDetail(id);
        return Result.success(vo);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    public Result<PageResult<RequestVO>> listByStatus(@RequestParam String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        PageResult<RequestVO> result = requestService.getByStatus(status, pageNum, pageSize);
        return Result.success(result);
    }

    private Long getUserId(UserDetails userDetails) {
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        return user.getId();
    }
}
