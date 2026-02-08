package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.StockInboundDTO;
import com.bishe.emergency.domain.dto.StockOutboundDTO;
import com.bishe.emergency.domain.vo.StockVO;
import java.util.List;

/**
 * 搴撳瓨鏈嶅姟鎺ュ彛
 */
public interface StockService {

    void inbound(StockInboundDTO dto, Long operatorId);

    List<StockVO> listStock(Long warehouseId, Long itemId);

    /**
     * 閲婃斁棰勫崰搴撳瓨
     * 
     * @param requestId  闇€姹傚崟ID
     * @param operatorId 鎿嶄綔浜?
     */
    void release(Long requestId, Long operatorId);

    /**
     * 鍑哄簱锛堟寜闇€姹傚崟鎵归噺锛?
     * 
     * @param dto        鍑哄簱DTO
     * @param operatorId 鎿嶄綔浜?
     */
    void outbound(StockOutboundDTO dto, Long operatorId);
}
