package com.bishe.emergency.service.impl;

import com.bishe.emergency.domain.vo.DashboardVO;
import com.bishe.emergency.domain.vo.RequestVO;
import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 浠〃鏉挎湇鍔″疄鐜?
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final RequestMapper requestMapper;
    private final StockMapper stockMapper;
    private final DeliveryMapper deliveryMapper;
    private final WarningMapper warningMapper;
    private final StatisticsMapper statisticsMapper;

    @Override
    public DashboardVO getDashboardStats() {
        DashboardVO vo = new DashboardVO();

        // 1. 寰呭鐞嗛渶姹傛暟锛堝緟瀹℃壒鐘舵€侊級
        List<RequestVO> pendingRequests = requestMapper.findByStatus("SUBMITTED");
        vo.setPendingRequests(pendingRequests != null ? pendingRequests.size() : 0);

        // 2. 搴撳瓨鎬婚噺
        Integer totalStock = stockMapper.getTotalStock();
        vo.setTotalStock(totalStock != null ? totalStock : 0);

        // 3. 閰嶉€佷腑浠诲姟鏁?
        List<com.bishe.emergency.domain.vo.DeliveryTaskVO> deliveringTasks = deliveryMapper.findAll("STARTED", null);
        vo.setDeliveringTasks(deliveringTasks != null ? deliveringTasks.size() : 0);

        // 4. 娲昏穬棰勮鏁?
        List<WarningVO> openWarnings = warningMapper.findAll("OPEN", null);
        vo.setOpenWarnings(openWarnings != null ? openWarnings.size() : 0);

        // 5. 鏈€鏂板姩鎬?
        vo.setActivities(getRecentActivities());

        // 6. 闇€姹傝秼鍔匡紙鐪熷疄鏁版嵁锛氭渶杩?澶╋級
        vo.setRequestTrend(getRealTrend());

        // 7. 鐗╄祫鍒嗗竷锛堢湡瀹炴暟鎹級
        vo.setCategoryDistribution(statisticsMapper.findCategoryDistribution());

        return vo;
    }

    /**
     * 鑾峰彇鐪熷疄瓒嬪娍鏁版嵁
     */
    private List<DashboardVO.TrendItem> getRealTrend() {
        List<Map<String, Object>> trendData = statisticsMapper.findDailyTrend(7);
        List<DashboardVO.TrendItem> result = new ArrayList<>();

        // 杞崲鏍煎紡
        if (trendData != null) {
            for (Map<String, Object> map : trendData) {
                DashboardVO.TrendItem item = new DashboardVO.TrendItem();
                Object dateObj = map.get("date");
                if (dateObj != null) {
                    item.setDate(dateObj.toString());
                }
                item.setRequestCount(((Number) map.getOrDefault("requestCount", 0)).intValue());
                item.setCompletedCount(((Number) map.getOrDefault("completedCount", 0)).intValue());
                result.add(item);
            }
        }
        return result;
    }

    /**
     * 鑾峰彇鏈€鏂板姩鎬?
     */
    private List<DashboardVO.ActivityItem> getRecentActivities() {
        List<DashboardVO.ActivityItem> activities = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime today = now.toLocalDate().atStartOfDay();

        // 鏈€杩戝叧闂殑闇€姹?
        List<RequestVO> closedRequests = requestMapper.findByStatus("CLOSED");
        if (closedRequests != null) {
            for (RequestVO req : closedRequests) {
                if (req.getClosedAt() != null) {
                    String time = formatActivityTime(req.getClosedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(time, "闇€姹傚崟 #" + req.getId() + " 宸插畬鎴?, "REQUEST",
                            req.getClosedAt()));
                }
            }
        }

        // 閰嶉€佷腑
        List<com.bishe.emergency.domain.vo.DeliveryTaskVO> deliveringTasks = deliveryMapper.findAll("STARTED", null);
        if (deliveringTasks != null) {
            for (com.bishe.emergency.domain.vo.DeliveryTaskVO task : deliveringTasks) {
                if (task.getStartedAt() != null) {
                    String time = formatActivityTime(task.getStartedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(time, "浠诲姟 #" + task.getRequestId() + " 姝ｅ湪閰嶉€?,
                            "DELIVERY", task.getStartedAt()));
                }
            }
        }

        // 棰勮
        List<WarningVO> openWarnings = warningMapper.findAll("OPEN", null);
        if (openWarnings != null) {
            for (WarningVO w : openWarnings) {
                String time = formatActivityTime(w.getCreatedAt(), today, timeFormatter, dateFormatter);
                activities.add(new DashboardVO.ActivityItem(time, "寮曞彂棰勮: " + w.getMessage(), "WARNING",
                        w.getCreatedAt()));
            }
        }

        activities.sort((a, b) -> b.getSortTime().compareTo(a.getSortTime()));
        return activities.size() > 10 ? activities.subList(0, 10) : activities;
    }

    /**
     * 鏍煎紡鍖栨椿鍔ㄦ椂闂?
     */
    private String formatActivityTime(LocalDateTime dateTime, LocalDateTime today,
            DateTimeFormatter timeFormatter, DateTimeFormatter dateFormatter) {
        if (dateTime.toLocalDate().equals(today.toLocalDate())) {
            return dateTime.format(timeFormatter);
        } else if (dateTime.toLocalDate().equals(today.toLocalDate().minusDays(1))) {
            return "鏄ㄥぉ " + dateTime.format(timeFormatter);
        } else {
            return dateTime.format(dateFormatter);
        }
    }
}
