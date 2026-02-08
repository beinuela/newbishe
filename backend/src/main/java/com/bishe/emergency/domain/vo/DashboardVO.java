package com.bishe.emergency.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 浠〃鏉挎暟鎹甐O
 */
@Data
public class DashboardVO {

    /**
     * 寰呭鐞嗛渶姹傛暟
     */
    private Integer pendingRequests;

    /**
     * 搴撳瓨鎬婚噺
     */
    private Integer totalStock;

    /**
     * 閰嶉€佷腑浠诲姟鏁?
     */
    private Integer deliveringTasks;

    /**
     * 娲昏穬棰勮鏁?
     */
    private Integer openWarnings;

    /**
     * 鏈€鏂板姩鎬佸垪琛?
     */
    private List<ActivityItem> activities;

    /**
     * 闇€姹傝秼鍔匡紙鏈€杩?澶╋級
     */
    private List<TrendItem> requestTrend;

    /**
     * 鐗╄祫鍒嗙被鍒嗗竷
     */
    private List<Map<String, Object>> categoryDistribution;

    @Data
    public static class ActivityItem {
        private String time;
        private String content;
        private String type; // REQUEST, DELIVERY, WARNING

        /** 鐢ㄤ簬鎺掑簭鐨勬椂闂存埑锛屼笉浼犺緭鍒板墠绔?*/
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
