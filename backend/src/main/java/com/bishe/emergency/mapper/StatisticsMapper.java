package com.bishe.emergency.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 缁熻 Mapper
 */
@Mapper
public interface StatisticsMapper {

        /**
         * 鏌ヨ閰嶉€佽€楁椂鍒楄〃锛堝垎閽燂級
         */
        List<Integer> findDeliveryDurations(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 缁熻涓存湡鎵规鍑哄簱鏁伴噺锛堟渶杩?0澶╋級
         */
        Integer sumExpiringOutQty(@Param("days") Integer days);

        /**
         * 缁熻鎬诲嚭搴撴暟閲忥紙鏈€杩?0澶╋級
         */
        Integer sumTotalOutQty(@Param("days") Integer days);

        /**
         * 缁熻褰撳墠涓存湡鎵规鏁伴噺
         */
        Integer countExpiringBatches(@Param("days") Integer days);

        /**
         * 缁熻鏌愰厤閫佸憳寰呭鐞嗕换鍔℃暟
         */
        Integer countPendingTasks(@Param("courierId") Long courierId);

        /**
         * 缁熻鐗╄祫闇€姹傞噺锛堟寜鏃堕棿鑼冨洿锛?
         */
        List<Map<String, Object>> sumRequestQtyByItem(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 鑾峰彇婊¤冻鐜囩粺璁?
         */
        Map<String, Object> findFulfillmentStats(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 鑾峰彇搴撳瓨椋庨櫓鏁版嵁
         */
        List<Map<String, Object>> findStockRiskData();

        /**
         * 鑾峰彇鐗╄祫娑堣€桾OP
         */
        List<Map<String, Object>> findItemConsumptionTop(@Param("limit") int limit,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        /**
         * 鑾峰彇绠楁硶瀵规瘮缁熻
         */
        List<Map<String, Object>> findAlgoCompareStats(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * 鑾峰彇姣忔棩闇€姹傝秼鍔跨粺璁?
         */
        List<Map<String, Object>> findDailyTrend(@Param("days") Integer days);

        /**
         * 鑾峰彇鐗╄祫鍒嗙被闇€姹傚垎甯冪粺璁?
         */
        List<Map<String, Object>> findCategoryDistribution();
}
