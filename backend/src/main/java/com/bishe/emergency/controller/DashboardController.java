package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.vo.DashboardVO;
import com.bishe.emergency.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 仪表板控制器 - 首页数据
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取仪表板统计数据
     */
    @GetMapping("/stats")
    public Result<DashboardVO> getStats() {
        DashboardVO vo = dashboardService.getDashboardStats();
        return Result.success(vo);
    }
}
