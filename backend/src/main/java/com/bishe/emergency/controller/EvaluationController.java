package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import com.bishe.emergency.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评估控制器 - Baseline对比评估
 */
@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    /**
     * 运行一次评估
     */
    @PostMapping("/evaluate")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<EvaluationResultVO> evaluate(
            @RequestParam Long requestId,
            @RequestParam String algoType,
            @RequestParam(defaultValue = "true") boolean save) {
        EvaluationResultVO result = evaluationService.evaluate(requestId, algoType, save);
        return Result.success(result);
    }

    /**
     * 对比所有算法
     */
    @PostMapping("/compare")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<EvaluationResultVO>> compareAll(@RequestParam Long requestId) {
        List<EvaluationResultVO> results = evaluationService.compareAll(requestId);
        return Result.success(results);
    }

    /**
     * 获取需求单的历史评估记录
     */
    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<EvaluationResultVO>> listRuns(@RequestParam Long requestId) {
        List<EvaluationResultVO> results = evaluationService.listRuns(requestId);
        return Result.success(results);
    }

    /**
     * 获取评估详情
     */
    @GetMapping("/{runId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<EvaluationResultVO> getRunDetail(@PathVariable Long runId) {
        EvaluationResultVO result = evaluationService.getRunDetail(runId);
        return Result.success(result);
    }
}
