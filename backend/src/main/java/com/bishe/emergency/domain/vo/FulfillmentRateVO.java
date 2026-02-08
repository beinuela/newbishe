package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 婊¤冻鐜囩粺璁O
 */
@Data
public class FulfillmentRateVO {
    /** 缁熻鏈熼棿寮€濮?*/
    private LocalDate startDate;
    /** 缁熻鏈熼棿缁撴潫 */
    private LocalDate endDate;
    /** 鎬婚渶姹傞噺 */
    private Integer totalRequested;
    /** 鎬婚€佽揪閲?*/
    private Integer totalDelivered;
    /** 婊¤冻鐜囷紙鐧惧垎姣旓級 */
    private BigDecimal fulfillmentRate;
    /** 瀹屾垚璁㈠崟鏁?*/
    private Integer completedOrders;
    /** 鎬昏鍗曟暟 */
    private Integer totalOrders;
    /** 鎸夋棩瓒嬪娍 */
    private List<DailyRate> dailyTrend;

    @Data
    public static class DailyRate {
        private LocalDate date;
        private Integer requested;
        private Integer delivered;
        private BigDecimal rate;
    }
}
