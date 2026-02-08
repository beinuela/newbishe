package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.entity.JobRunLog;
import com.bishe.emergency.service.JobRunLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鍚庡彴浠诲姟杩愯鏃ュ織
 */
@Tag(name = "AdminJobController")
@RestController
@RequestMapping("/api/admin/jobs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminJobController {

    private final JobRunLogService jobRunLogService;

    @Operation(summary = "list")
    @GetMapping("/runs")
    public Result<PageResult<JobRunLog>> list(
            @RequestParam(required = false) String jobName,
            @RequestParam(required = false) Integer success,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(jobRunLogService.list(jobName, success, pageNum, pageSize));
    }

    @Operation(summary = "detail")
    @GetMapping("/runs/{id}")
    public Result<JobRunLog> detail(@PathVariable Long id) {
        return Result.success(jobRunLogService.detail(id));
    }
}



