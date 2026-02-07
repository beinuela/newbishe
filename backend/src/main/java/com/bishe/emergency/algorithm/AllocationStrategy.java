package com.bishe.emergency.algorithm;

import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.entity.Stock;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import java.util.List;
import java.util.Map;

/**
 * 分配策略接口 - 用于Baseline对比评估
 */
public interface AllocationStrategy {

    /**
     * 策略类型
     */
    String getAlgoType();

    /**
     * 策略名称（中文）
     */
    String getAlgoName();

    /**
     * 模拟分配（不影响真实库存）
     * 
     * @param request       需求单
     * @param requestItems  需求明细
     * @param warehouses    可用仓库列表（按距离排序）
     * @param stockSnapshot 库存快照 (key: warehouseId:batchId, value: availableQty)
     * @return 评估结果
     */
    EvaluationResultVO simulate(
            Request request,
            List<RequestItem> requestItems,
            List<WarehouseWithDistance> warehouses,
            Map<String, StockSnapshot> stockSnapshot);

    /**
     * 仓库与距离封装
     */
    class WarehouseWithDistance {
        public Warehouse warehouse;
        public double distanceKm;

        public WarehouseWithDistance(Warehouse warehouse, double distanceKm) {
            this.warehouse = warehouse;
            this.distanceKm = distanceKm;
        }
    }

    /**
     * 库存快照
     */
    class StockSnapshot {
        public Long stockId;
        public Long warehouseId;
        public Long itemBatchId;
        public Long itemId;
        public String batchNo;
        public java.time.LocalDate expireDate;
        public int availableQty;

        public StockSnapshot(Stock stock, Long itemId, String batchNo, java.time.LocalDate expireDate) {
            this.stockId = stock.getId();
            this.warehouseId = stock.getWarehouseId();
            this.itemBatchId = stock.getItemBatchId();
            this.itemId = itemId;
            this.batchNo = batchNo;
            this.expireDate = expireDate;
            this.availableQty = stock.getQtyAvailable();
        }
    }
}
