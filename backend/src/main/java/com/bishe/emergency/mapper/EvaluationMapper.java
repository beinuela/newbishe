package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.EvaluationItem;
import com.bishe.emergency.domain.entity.EvaluationRun;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 璇勪及鏁版嵁Mapper
 */
@Mapper
public interface EvaluationMapper {

    @Insert("INSERT INTO evaluation_run(request_id, algo_type, fulfillment_rate, total_distance_km, " +
            "warehouses_used, near_expiry_qty, metrics_json, plan_json, explain_json, created_by) " +
            "VALUES(#{requestId}, #{algoType}, #{fulfillmentRate}, #{totalDistanceKm}, " +
            "#{warehousesUsed}, #{nearExpiryQty}, #{metricsJson}, #{planJson}, #{explainJson}, #{createdBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(EvaluationRun run);

    @Select("SELECT * FROM evaluation_run WHERE id = #{id}")
    EvaluationRun findById(Long id);

    @Select("SELECT * FROM evaluation_run WHERE request_id = #{requestId} ORDER BY created_at DESC")
    List<EvaluationRun> findByRequestId(Long requestId);

    @Insert("INSERT INTO evaluation_item(run_id, warehouse_id, item_id, item_batch_id, qty, expire_date) " +
            "VALUES(#{runId}, #{warehouseId}, #{itemId}, #{itemBatchId}, #{qty}, #{expireDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertItem(EvaluationItem item);

    @Select("SELECT * FROM evaluation_item WHERE run_id = #{runId}")
    List<EvaluationItem> findItemsByRunId(Long runId);
}
