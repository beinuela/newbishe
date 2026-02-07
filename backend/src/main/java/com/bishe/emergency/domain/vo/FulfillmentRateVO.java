package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 满足率统计VO
 */
@Data
public class FulfillmentRateVO {
    /** 统计期间开始 */
    private LocalDate startDate;
    /** 统计期间结束 */
    private LocalDate endDate;
    /** 总需求量 */
    private Integer totalRequested;
    /** 总送达量 */
    private Integer totalDelivered;
    /** 满足率（百分比） */
    private BigDecimal fulfillmentRate;
    /** 完成订单数 */
    private Integer completedOrders;
    /** 总订单数 */
    private Integer totalOrders;
    /** 按日趋势 */
    private List<DailyRate> dailyTrend;

    @Data
    public static class DailyRate {
        private LocalDate date;
        private Integer requested;
        private Integer delivered;
        private BigDecimal rate;
    }
}
