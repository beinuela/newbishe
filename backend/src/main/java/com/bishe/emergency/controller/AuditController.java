package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.domain.vo.RequestVO;
import com.bishe.emergency.mapper.SysUserMapper;
import com.bishe.emergency.service.RequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * Audit controller.
 */
@Tag(name = "Audit")
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final RequestService requestService;
    private final SysUserMapper userMapper;

    @Operation(summary = "List pending requests for auditor")
    @GetMapping("/todo")
    @PreAuthorize("hasRole('AUDITOR')")
    public Result<PageResult<RequestVO>> todo(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        PageResult<RequestVO> result = requestService.getTodoForAuditor(keyword, priority, pageNum, pageSize);
        return Result.success(result);
    }

    @Operation(summary = "Audit request")
    @PostMapping("/requests/{id}")
    @PreAuthorize("hasRole('AUDITOR')")
    @Log("Audit request")
    public Result<Void> audit(@PathVariable Long id,
            @RequestBody @Valid RequestAuditDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        dto.setRequestId(id);
        SysUser user = userMapper.findByUsername(userDetails.getUsername());
        requestService.audit(dto, user.getId());
        return Result.success();
    }
}
