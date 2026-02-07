package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.vo.StockVO;
import java.util.List;

/**
 * 库存服务接口
 */
public interface StockService {

    void inbound(StockInboundDTO dto, Long operatorId);

    List<StockVO> listStock(Long warehouseId, Long itemId);

    /**
     * 释放预占库存
     * 
     * @param requestId  需求单ID
     * @param operatorId 操作人
     */
    void release(Long requestId, Long operatorId);

    /**
     * 出库（按需求单批量）
     * 
     * @param dto        出库DTO
     * @param operatorId 操作人
     */
    void outbound(StockOutboundDTO dto, Long operatorId);
}
