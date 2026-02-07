package com.bishe.emergency.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计 Mapper
 */
@Mapper
public interface StatisticsMapper {

        /**
         * 查询配送耗时列表（分钟）
         */
        List<Integer> findDeliveryDurations(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 统计临期批次出库数量（最近30天）
         */
        Integer sumExpiringOutQty(@Param("days") Integer days);

        /**
         * 统计总出库数量（最近30天）
         */
        Integer sumTotalOutQty(@Param("days") Integer days);

        /**
         * 统计当前临期批次数量
         */
        Integer countExpiringBatches(@Param("days") Integer days);

        /**
         * 统计某配送员待处理任务数
         */
        Integer countPendingTasks(@Param("courierId") Long courierId);

        /**
         * 统计物资需求量（按时间范围）
         */
        List<Map<String, Object>> sumRequestQtyByItem(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 获取满足率统计
         */
        Map<String, Object> findFulfillmentStats(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 获取库存风险数据
         */
        List<Map<String, Object>> findStockRiskData();

        /**
         * 获取物资消耗TOP
         */
        List<Map<String, Object>> findItemConsumptionTop(@Param("limit") int limit,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        /**
         * 获取算法对比统计
         */
        List<Map<String, Object>> findAlgoCompareStats(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 获取每日需求趋势统计
         */
        List<Map<String, Object>> findDailyTrend(@Param("days") Integer days);

        /**
         * 获取物资分类需求分布统计
         */
        List<Map<String, Object>> findCategoryDistribution();
}
