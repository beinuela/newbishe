package com.bishe.emergency.domain.vo;

import lombok.Data;
import java.util.List;

/**
 * 配送员推荐VO
 */
@Data
public class CourierRecommendVO {
    private Long courierId;
    private String name;
    private Double score; // 综合评分 (0-100)
    private Double distanceKm; // 距离（公里）
    private Integer pendingCount; // 待处理任务数
    private Integer locationAgeMin; // 位置更新时间（分钟）
    private List<String> reasons; // 推荐理由
}
