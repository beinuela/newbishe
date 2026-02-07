package com.bishe.emergency.service;

import com.bishe.emergency.domain.vo.AllocationVO;

/**
 * 分配服务接口
 */
public interface AllocationService {

    /**
     * 运行智能分配算法
     */
    AllocationVO allocate(Long requestId);

    /**
     * 确认分配（预占库存）
     */
    void confirm(Long requestId, Long operatorId);

    /**
     * 获取分配结果
     */
    AllocationVO getByRequestId(Long requestId);
}
