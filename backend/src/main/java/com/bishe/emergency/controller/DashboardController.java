package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.vo.DashboardVO;
import com.bishe.emergency.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 浠〃鏉挎帶鍒跺櫒 - 棣栭〉鏁版嵁
 */
@Tag(name = "DashboardController")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 鑾峰彇浠〃鏉跨粺璁℃暟鎹?
     */
    @Operation(summary = "getStats")
    @GetMapping("/stats")
    public Result<DashboardVO> getStats() {
        DashboardVO vo = dashboardService.getDashboardStats();
        return Result.success(vo);
    }
}



