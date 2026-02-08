package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 閰嶉€佸憳鎺ㄨ崘VO
 */
@Data
public class CourierRecommendVO {
    private Long courierId;
    private String name;
    private Double score; // 缁煎悎璇勫垎 (0-100)
    private Double distanceKm; // 璺濈锛堝叕閲岋級
    private Integer pendingCount; // 寰呭鐞嗕换鍔℃暟
    private Integer locationAgeMin; // 浣嶇疆鏇存柊鏃堕棿锛堝垎閽燂級
    private List<String> reasons; // 鎺ㄨ崘鐞嗙敱
}
