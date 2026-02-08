package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Stock;
import com.bishe.emergency.domain.entity.StockTxn;
import com.bishe.emergency.domain.vo.StockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 库存Mapper
 */
@Mapper
public interface StockMapper {

    List<StockVO> findStocks(@Param("warehouseId") Long warehouseId, @Param("itemId") Long itemId);

    Stock findById(@Param("id") Long id);

    Stock findByWarehouseAndBatch(@Param("warehouseId") Long warehouseId, @Param("itemBatchId") Long itemBatchId);

    /**
     * 查询仓库中某物资的所有库存（按批次有效期排序，临期优先）
     */
    List<Stock> findByWarehouseAndItem(@Param("warehouseId") Long warehouseId, @Param("itemId") Long itemId);

    int insert(Stock stock);

    /**
     * 条件更新：入库增加可用库存
     */
    int increaseAvailable(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 条件更新：预占库存（可用减少，预占增加）
     * 返回影响行数，=0表示库存不足
     */
    int reserveStock(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 条件更新：释放预占（预占减少，可用增加）
     */
    int releaseStock(@Param("id") Long id, @Param("qty") Integer qty);

    /**
     * 条件更新：出库（预占减少）
     */
    int outboundStock(@Param("id") Long id, @Param("qty") Integer qty);

    // 流水
    int insertTxn(StockTxn txn);

    List<StockTxn> findTxnByRef(@Param("refType") String refType, @Param("refId") Long refId);

    /**
     * 按仓库和物资汇总库存（预警检测用）
     */
    List<java.util.Map<String, Object>> findStockSummaryByWarehouseItem();

    /**
     * 查询即将到期的批次（预警检测用）
     */
    List<java.util.Map<String, Object>> findExpiringBatches(@Param("threshold") java.time.LocalDate threshold);

    /**
     * 按物资ID查询所有库存
     */
    List<Stock> findByItemId(@Param("itemId") Long itemId);

    /**
     * 按物资统计总可用库存（不含预占）
     */
    Integer sumAvailableByItemId(@Param("itemId") Long itemId);

    /**
     * 获取库存总量（仪表板统计用）
     */
    Integer getTotalStock();
}
