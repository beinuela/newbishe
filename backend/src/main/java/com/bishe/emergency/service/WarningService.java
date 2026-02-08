package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.domain.vo.JobExecutionStatVO;
import java.util.List;

/**
 * 预警服务接口
 */
public interface WarningService {

    /**
     * 检测低库存预警
     */
    JobExecutionStatVO detectLowStock();

    /**
     * 检测临期预警
     */
    JobExecutionStatVO detectExpiring();

    /**
     * 获取预警列表
     */
    List<WarningVO> list(String status, String type);

    /**
     * 处理预警
     */
    void resolve(Long warningId, Long operatorId);
}
