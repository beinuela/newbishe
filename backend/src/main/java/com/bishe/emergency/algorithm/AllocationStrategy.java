package com.bishe.emergency.algorithm;

import com.bishe.emergency.domain.entity.Request;
import com.bishe.emergency.domain.entity.RequestItem;
import com.bishe.emergency.domain.entity.Stock;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import java.util.List;
import java.util.Map;

/**
 * 鍒嗛厤绛栫暐鎺ュ彛 - 鐢ㄤ簬Baseline瀵规瘮璇勪及
 */
public interface AllocationStrategy {

    /**
     * 绛栫暐绫诲瀷
     */
    String getAlgoType();

    /**
     * 绛栫暐鍚嶇О锛堜腑鏂囷級
     */
    String getAlgoName();

    /**
     * 妯℃嫙鍒嗛厤锛堜笉褰卞搷鐪熷疄搴撳瓨锛?
     * 
     * @param request       闇€姹傚崟
     * @param requestItems  闇€姹傛槑缁?
     * @param warehouses    鍙敤浠撳簱鍒楄〃锛堟寜璺濈鎺掑簭锛?
     * @param stockSnapshot 搴撳瓨蹇収 (key: warehouseId:batchId, value: availableQty)
     * @return 璇勪及缁撴灉
     */
    EvaluationResultVO simulate(
            Request request,
            List<RequestItem> requestItems,
            List<WarehouseWithDistance> warehouses,
            Map<String, StockSnapshot> stockSnapshot);

    /**
     * 浠撳簱涓庤窛绂诲皝瑁?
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
     * 搴撳瓨蹇収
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
