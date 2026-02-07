package com.bishe.emergency.service.impl;

import com.bishe.emergency.config.BusinessProperties;
import com.bishe.emergency.domain.entity.Item;
import com.bishe.emergency.domain.entity.ItemBatch;
import com.bishe.emergency.domain.entity.Warning;
import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.mapper.StockMapper;
import com.bishe.emergency.mapper.WarehouseMapper;
import com.bishe.emergency.mapper.WarningMapper;
import com.bishe.emergency.service.WarningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Warning service implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarningServiceImpl implements WarningService {

    private final WarningMapper warningMapper;
    private final StockMapper stockMapper;
    private final ItemMapper itemMapper;
    private final WarehouseMapper warehouseMapper;
    private final BusinessProperties businessProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void detectLowStock() {
        log.info("Detect low stock warnings...");

        List<Map<String, Object>> stockSummary = stockMapper.findStockSummaryByWarehouseItem();

        for (Map<String, Object> row : stockSummary) {
            Long warehouseId = ((Number) row.get("warehouseId")).longValue();
            Long itemId = ((Number) row.get("itemId")).longValue();
            int totalAvailable = ((Number) row.get("totalAvailable")).intValue();

            Item item = itemMapper.findById(itemId);
            if (item == null || item.getSafetyStock() == null || item.getSafetyStock() <= 0) {
                continue;
            }

            if (totalAvailable < item.getSafetyStock()) {
                String uniqKey = "LOW_STOCK_" + warehouseId + "_" + itemId;
                Warning existing = warningMapper.findByUniqKeyAndStatus(uniqKey, "OPEN");
                if (existing == null) {
                    Warning warning = new Warning();
                    warning.setType("LOW_STOCK");
                    warning.setLevel(totalAvailable < item.getSafetyStock() / 2 ? 1 : 2);
                    warning.setWarehouseId(warehouseId);
                    warning.setItemId(itemId);
                    warning.setMessage(String.format(
                            "Item [%s] available %d below safety %d",
                            item.getName(), totalAvailable, item.getSafetyStock()));
                    warning.setStatus("OPEN");
                    warning.setUniqKey(uniqKey);
                    warningMapper.insert(warning);

                    log.info("Low stock warning created: warehouseId={}, itemId={}, available={}, safety={}",
                            warehouseId, itemId, totalAvailable, item.getSafetyStock());
                }
            }
        }

        log.info("Low stock detection finished.");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void detectExpiring() {
        log.info("Detect expiring stock warnings...");

        int nearExpiryDays = businessProperties.getAllocation().getNearExpiryDays();
        LocalDate threshold = LocalDate.now().plusDays(nearExpiryDays);

        List<Map<String, Object>> expiringBatches = stockMapper.findExpiringBatches(threshold);

        for (Map<String, Object> row : expiringBatches) {
            Long warehouseId = ((Number) row.get("warehouseId")).longValue();
            Long batchId = ((Number) row.get("batchId")).longValue();
            Long itemId = ((Number) row.get("itemId")).longValue();
            int available = ((Number) row.get("available")).intValue();
            LocalDate expireDate = (LocalDate) row.get("expireDate");

            if (available <= 0) {
                continue;
            }

            String uniqKey = "EXPIRE_SOON_" + warehouseId + "_" + batchId;
            Warning existing = warningMapper.findByUniqKeyAndStatus(uniqKey, "OPEN");
            if (existing == null) {
                ItemBatch batch = itemMapper.findBatchById(batchId);
                Item item = itemMapper.findById(itemId);

                int daysLeft = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expireDate);

                Warning warning = new Warning();
                warning.setType("EXPIRE_SOON");
                warning.setLevel(daysLeft <= 7 ? 1 : (daysLeft <= 15 ? 2 : 3));
                warning.setWarehouseId(warehouseId);
                warning.setItemId(itemId);
                warning.setItemBatchId(batchId);
                warning.setMessage(String.format(
                        "Item [%s] batch [%s] expires on %s in %d days, available %d",
                        item != null ? item.getName() : "UNKNOWN",
                        batch != null ? batch.getBatchNo() : "UNKNOWN",
                        expireDate, daysLeft, available));
                warning.setStatus("OPEN");
                warning.setUniqKey(uniqKey);
                warningMapper.insert(warning);

                log.info("Expiring warning created: batchId={}, expireDate={}, daysLeft={}",
                        batchId, expireDate, daysLeft);
            }
        }

        log.info("Expiring detection finished.");
    }

    @Override
    public List<WarningVO> list(String status, String type) {
        List<WarningVO> list = warningMapper.findList(status, type);

        for (WarningVO vo : list) {
            if ("OPEN".equals(vo.getStatus())) {
                switch (vo.getType()) {
                    case "LOW_STOCK":
                        vo.setSuggestedAction("Replenish stock");
                        break;
                    case "EXPIRE_SOON":
                        vo.setSuggestedAction("Use soon or transfer stock");
                        break;
                    case "DEMAND_SURGE":
                        vo.setSuggestedAction("Increase stock and review demand");
                        break;
                    default:
                        vo.setSuggestedAction("Check warning");
                }
            }
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resolve(Long warningId, Long operatorId) {
        warningMapper.resolve(warningId, operatorId);
        log.info("Warning resolved: warningId={}, operatorId={}", warningId, operatorId);
    }
}