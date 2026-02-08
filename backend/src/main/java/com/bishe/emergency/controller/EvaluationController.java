package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import com.bishe.emergency.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 璇勪及鎺у埗鍣?- Baseline瀵规瘮璇勪及
 */
@Tag(name = "EvaluationController")
@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    /**
     * 杩愯涓€娆¤瘎浼?
     */
    @Operation(summary = "evaluate")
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
     * 瀵规瘮鎵€鏈夌畻娉?
     */
    @Operation(summary = "compareAll")
    @PostMapping("/compare")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<EvaluationResultVO>> compareAll(@RequestParam Long requestId) {
        List<EvaluationResultVO> results = evaluationService.compareAll(requestId);
        return Result.success(results);
    }

    /**
     * 鑾峰彇闇€姹傚崟鐨勫巻鍙茶瘎浼拌褰?
     */
    @Operation(summary = "listRuns")
    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<EvaluationResultVO>> listRuns(@RequestParam Long requestId) {
        List<EvaluationResultVO> results = evaluationService.listRuns(requestId);
        return Result.success(results);
    }

    /**
     * 鑾峰彇璇勪及璇︽儏
     */
    @Operation(summary = "getRunDetail")
    @GetMapping("/{runId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<EvaluationResultVO> getRunDetail(@PathVariable Long runId) {
        EvaluationResultVO result = evaluationService.getRunDetail(runId);
        return Result.success(result);
    }
}



