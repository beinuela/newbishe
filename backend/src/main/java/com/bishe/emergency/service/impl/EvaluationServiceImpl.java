package com.bishe.emergency.service.impl;

import com.bishe.emergency.algorithm.AllocationStrategy;
import com.bishe.emergency.algorithm.AllocationStrategy.StockSnapshot;
import com.bishe.emergency.algorithm.AllocationStrategy.WarehouseWithDistance;
import com.bishe.emergency.algorithm.DistanceCalculator;
import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.domain.vo.EvaluationResultVO;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.EvaluationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 璇勪及鏈嶅姟瀹炵幇 - Baseline瀵规瘮璇勪及
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final List<AllocationStrategy> strategies;
    private final RequestMapper requestMapper;
    private final StockMapper stockMapper;
    private final WarehouseMapper warehouseMapper;
    private final ItemMapper itemMapper;
    private final EvaluationMapper evaluationMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EvaluationResultVO evaluate(Long requestId, String algoType, boolean save) {
        Request request = requestMapper.findById(requestId);
        if (request == null) {
            throw new BizException(ErrorCode.BIZ_4005, "闇€姹傚崟涓嶅瓨鍦?);
        }

        // 鎵惧埌瀵瑰簲绛栫暐
        AllocationStrategy strategy = strategies.stream()
                .filter(s -> s.getAlgoType().equals(algoType))
                .findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.BIZ_4004, "涓嶆敮鎸佺殑绠楁硶绫诲瀷: " + algoType));

        // 鍑嗗鏁版嵁
        List<RequestItem> requestItems = requestMapper.findItemEntitiesByRequestId(requestId);
        List<WarehouseWithDistance> warehouses = buildWarehouseList(request);
        Map<String, StockSnapshot> stockSnapshot = buildStockSnapshot(requestItems);

        // 鎵ц妯℃嫙
        EvaluationResultVO result = strategy.simulate(request, requestItems, warehouses, stockSnapshot);
        result.setCreatedAt(LocalDateTime.now());

        // 淇濆瓨缁撴灉
        if (save) {
            saveEvaluationRun(result, requestId);
        }

        return result;
    }

    @Override
    public List<EvaluationResultVO> compareAll(Long requestId) {
        List<EvaluationResultVO> results = new ArrayList<>();

        for (AllocationStrategy strategy : strategies) {
            try {
                EvaluationResultVO result = evaluate(requestId, strategy.getAlgoType(), true);
                results.add(result);
            } catch (Exception e) {
                log.warn("璇勪及绛栫暐 {} 澶辫触: {}", strategy.getAlgoType(), e.getMessage());
            }
        }

        return results;
    }

    @Override
    public List<EvaluationResultVO> listRuns(Long requestId) {
        List<EvaluationRun> runs = evaluationMapper.findByRequestId(requestId);
        List<EvaluationResultVO> results = new ArrayList<>();

        for (EvaluationRun run : runs) {
            EvaluationResultVO vo = convertRunToVO(run);
            results.add(vo);
        }

        return results;
    }

    @Override
    public EvaluationResultVO getRunDetail(Long runId) {
        EvaluationRun run = evaluationMapper.findById(runId);
        if (run == null) {
            throw new BizException(ErrorCode.BIZ_4005, "璇勪及璁板綍涓嶅瓨鍦?);
        }
        return convertRunToVO(run);
    }

    private List<WarehouseWithDistance> buildWarehouseList(Request request) {
        Location destLocation = warehouseMapper.findLocationById(request.getRequesterLocationId());
        List<Warehouse> warehouses = warehouseMapper.findAll();
        List<WarehouseWithDistance> result = new ArrayList<>();

        for (Warehouse wh : warehouses) {
            Location whLoc = warehouseMapper.findLocationById(wh.getLocationId());
            double distance = 0;
            if (destLocation != null && whLoc != null
                    && destLocation.getLatitude() != null && whLoc.getLatitude() != null) {
                distance = DistanceCalculator.calculateDistance(
                        whLoc.getLatitude().doubleValue(), whLoc.getLongitude().doubleValue(),
                        destLocation.getLatitude().doubleValue(), destLocation.getLongitude().doubleValue());
            }
            result.add(new WarehouseWithDistance(wh, distance));
        }

        result.sort(Comparator.comparingDouble(w -> w.distanceKm));
        return result;
    }

    private Map<String, StockSnapshot> buildStockSnapshot(List<RequestItem> requestItems) {
        Map<String, StockSnapshot> snapshot = new HashMap<>();

        Set<Long> itemIds = new HashSet<>();
        for (RequestItem ri : requestItems) {
            itemIds.add(ri.getItemId());
        }

        for (Long itemId : itemIds) {
            List<Stock> stocks = stockMapper.findByItemId(itemId);
            for (Stock stock : stocks) {
                ItemBatch batch = itemMapper.findBatchById(stock.getItemBatchId());
                if (batch != null) {
                    String key = stock.getWarehouseId() + ":" + stock.getItemBatchId();
                    snapshot.put(key, new StockSnapshot(stock, itemId, batch.getBatchNo(), batch.getExpireDate()));
                }
            }
        }

        return snapshot;
    }

    private void saveEvaluationRun(EvaluationResultVO result, Long requestId) {
        try {
            EvaluationRun run = new EvaluationRun();
            run.setRequestId(requestId);
            run.setAlgoType(result.getAlgoType());
            run.setFulfillmentRate(result.getMetrics().getFulfillmentRate());
            run.setTotalDistanceKm(result.getMetrics().getEstimatedDistanceKm());
            run.setWarehousesUsed(result.getMetrics().getWarehousesUsed());
            run.setNearExpiryQty(result.getMetrics().getNearExpiryUsageQty());
            run.setMetricsJson(objectMapper.writeValueAsString(result.getMetrics()));
            run.setPlanJson(objectMapper.writeValueAsString(result.getPlanItems()));
            run.setExplainJson(
                    result.getExplain() != null ? objectMapper.writeValueAsString(result.getExplain()) : null);
            evaluationMapper.insert(run);
            result.setRunId(run.getId());
        } catch (Exception e) {
            log.error("淇濆瓨璇勪及缁撴灉澶辫触", e);
        }
    }

    private EvaluationResultVO convertRunToVO(EvaluationRun run) {
        EvaluationResultVO vo = new EvaluationResultVO();
        vo.setRunId(run.getId());
        vo.setRequestId(run.getRequestId());
        vo.setAlgoType(run.getAlgoType());
        vo.setCreatedAt(run.getCreatedAt());

        // 璁剧疆绠楁硶鍚嶇О
        strategies.stream()
                .filter(s -> s.getAlgoType().equals(run.getAlgoType()))
                .findFirst()
                .ifPresent(s -> vo.setAlgoName(s.getAlgoName()));

        // 鏋勫缓鎸囨爣
        EvaluationResultVO.Metrics metrics = new EvaluationResultVO.Metrics();
        metrics.setFulfillmentRate(run.getFulfillmentRate());
        metrics.setEstimatedDistanceKm(run.getTotalDistanceKm());
        metrics.setWarehousesUsed(run.getWarehousesUsed());
        metrics.setNearExpiryUsageQty(run.getNearExpiryQty());
        vo.setMetrics(metrics);

        return vo;
    }
}
