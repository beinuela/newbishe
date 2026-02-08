package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Stock;
import com.bishe.emergency.domain.entity.StockTxn;
import com.bishe.emergency.domain.vo.StockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 搴撳瓨Mapper
 */
@Mapper
public interface StockMapper {

    List<StockVO> findStocks(@Param("warehouseId") Long warehouseId, @Param("itemId") Long itemId);

    Stock findById(@Param("id") Long id);

    Stock findByWarehouseAndBatch(@Param("warehouseId") Long warehouseId, @Param("itemBatchId") Long itemBatchId);

    /**
     * 鏌ヨ浠撳簱涓煇鐗╄祫鐨勬墍鏈夊簱瀛橈紙鎸夋壒娆℃湁鏁堟湡鎺掑簭锛屼复鏈熶紭鍏堬級
     */
    List<Stock> findByWarehouseAndItem(@Param("warehouseId") Long warehouseId, @Param("itemId") Long itemId);

    int insert(Stock stock);

    /**
     * 鏉′欢鏇存柊锛氬叆搴撳鍔犲彲鐢ㄥ簱瀛?
     */
    int increaseAvailable(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 鏉′欢鏇存柊锛氶鍗犲簱瀛橈紙鍙敤鍑忓皯锛岄鍗犲鍔狅級
     * 杩斿洖褰卞搷琛屾暟锛?0琛ㄧず搴撳瓨涓嶈冻
     */
    int reserveStock(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 鏉′欢鏇存柊锛氶噴鏀鹃鍗狅紙棰勫崰鍑忓皯锛屽彲鐢ㄥ鍔狅級
     */
    int releaseStock(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 鏉′欢鏇存柊锛氬嚭搴擄紙棰勫崰鍑忓皯锛?
     */
    int outboundStock(@Param("id") Long id, @Param("qty") Integer qty);

    // 娴佹按
    int insertTxn(StockTxn txn);

    List<StockTxn> findTxnByRef(@Param("refType") String refType, @Param("refId") Long refId);

    /**
     * 鎸変粨搴撳拰鐗╄祫姹囨€诲簱瀛橈紙棰勮妫€娴嬬敤锛?
     */
    List<java.util.Map<String, Object>> findStockSummaryByWarehouseItem();

    /**
     * 鏌ヨ鍗冲皢鍒版湡鐨勬壒娆★紙棰勮妫€娴嬬敤锛?
     */
    List<java.util.Map<String, Object>> findExpiringBatches(@Param("threshold") java.time.LocalDate threshold);

    /**
     * 鎸夌墿璧処D鏌ヨ鎵€鏈夊簱瀛?     */
    List<Stock> findByItemId(@Param("itemId") Long itemId);

    /**
     * 鎸夌墿璧勭粺璁℃€诲彲鐢ㄥ簱瀛橈紙涓嶅惈棰勫崰锛?     */
    Integer sumAvailableByItemId(@Param("itemId") Long itemId);

    /**
     * 鑾峰彇搴撳瓨鎬婚噺锛堜华琛ㄦ澘缁熻鐢級
     */
    Integer getTotalStock();
}
