package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.WarningVO;
import java.util.List;

/**
 * 预警服务接口
 */
public interface WarningService {

    /**
     * 检测低库存预警
     */
    void detectLowStock();

    /**
     * 检测临期预警
     */
    void detectExpiring();

    /**
     * 获取预警列表
     */
    List<WarningVO> list(String status, String type);

    /**
     * 处理预警
     */
    void resolve(Long warningId, Long operatorId);
}
