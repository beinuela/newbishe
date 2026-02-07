package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.DashboardVO;

/**
 * 仪表板服务接口
 */
public interface DashboardService {

    /**
     * 获取仪表板统计数据
     */
    DashboardVO getDashboardStats();
}
