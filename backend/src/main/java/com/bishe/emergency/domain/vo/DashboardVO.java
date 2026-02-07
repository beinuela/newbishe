package com.bishe.emergency.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 仪表板数据VO
 */
@Data
public class DashboardVO {

    /**
     * 待处理需求数
     */
    private Integer pendingRequests;

    /**
     * 库存总量
     */
    private Integer totalStock;

    /**
     * 配送中任务数
     */
    private Integer deliveringTasks;

    /**
     * 活跃预警数
     */
    private Integer openWarnings;

    /**
     * 最新动态列表
     */
    private List<ActivityItem> activities;

    /**
     * 需求趋势（最近7天）
     */
    private List<TrendItem> requestTrend;

    /**
     * 物资分类分布
     */
    private List<Map<String, Object>> categoryDistribution;

    @Data
    public static class ActivityItem {
        private String time;
        private String content;
        private String type; // REQUEST, DELIVERY, WARNING

        /** 用于排序的时间戳，不传输到前端 */
        @JsonIgnore
        private LocalDateTime sortTime;

        public ActivityItem() {
        }

        public ActivityItem(String time, String content, String type, LocalDateTime sortTime) {
            this.time = time;
            this.content = content;
            this.type = type;
            this.sortTime = sortTime;
        }
    }

    @Data
    public static class TrendItem {
        private String date;
        private Integer requestCount;
        private Integer completedCount;
    }
}
