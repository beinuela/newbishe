﻿﻿﻿package com.bishe.emergency.service.impl;

import com.bishe.emergency.domain.vo.DashboardVO;
import com.bishe.emergency.domain.vo.DeliveryTaskVO;
import com.bishe.emergency.domain.vo.RequestVO;
import com.bishe.emergency.domain.vo.WarningVO;
import com.bishe.emergency.mapper.DeliveryMapper;
import com.bishe.emergency.mapper.RequestMapper;
import com.bishe.emergency.mapper.StatisticsMapper;
import com.bishe.emergency.mapper.StockMapper;
import com.bishe.emergency.mapper.WarningMapper;
import com.bishe.emergency.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 首页看板服务实现。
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
        vo.setPendingRequests(0);
        vo.setTotalStock(0);
        vo.setDeliveringTasks(0);
        vo.setOpenWarnings(0);
        vo.setActivities(new ArrayList<>());
        vo.setRequestTrend(new ArrayList<>());
        vo.setCategoryDistribution(new ArrayList<>());

        try {
            List<RequestVO> pendingRequests = requestMapper.findByStatus("SUBMITTED");
            vo.setPendingRequests(pendingRequests != null ? pendingRequests.size() : 0);
        } catch (Exception e) {
            log.warn("Load pending request count failed", e);
        }

        try {
            Integer totalStock = stockMapper.getTotalStock();
            vo.setTotalStock(totalStock != null ? totalStock : 0);
        } catch (Exception e) {
            log.warn("Load total stock failed", e);
        }

        List<DeliveryTaskVO> deliveringTasks = findDeliveringTasksSafe();
        vo.setDeliveringTasks(deliveringTasks.size());

        List<WarningVO> openWarnings = findOpenWarningsSafe();
        vo.setOpenWarnings(openWarnings.size());

        vo.setActivities(getRecentActivities(deliveringTasks, openWarnings));

        try {
            vo.setRequestTrend(getRealTrend());
        } catch (Exception e) {
            log.warn("Load request trend failed", e);
        }

        try {
            vo.setCategoryDistribution(statisticsMapper.findCategoryDistribution());
        } catch (Exception e) {
            log.warn("Load category distribution failed", e);
        }

        return vo;
    }

    /**
     * 获取近7日需求趋势。
     */
    private List<DashboardVO.TrendItem> getRealTrend() {
        List<Map<String, Object>> trendData = statisticsMapper.findDailyTrend(7);
        List<DashboardVO.TrendItem> result = new ArrayList<>();
        if (trendData == null) {
            return result;
        }

        for (Map<String, Object> map : trendData) {
            DashboardVO.TrendItem item = new DashboardVO.TrendItem();
            Object dateObj = map.get("date");
            if (dateObj != null) {
                item.setDate(dateObj.toString());
            }
            item.setRequestCount(toInt(map.get("requestCount")));
            item.setCompletedCount(toInt(map.get("completedCount")));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取最近动态。
     */
    private List<DashboardVO.ActivityItem> getRecentActivities(List<DeliveryTaskVO> deliveringTasks,
            List<WarningVO> openWarnings) {
        List<DashboardVO.ActivityItem> activities = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();

        try {
            List<RequestVO> closedRequests = requestMapper.findByStatus("CLOSED");
            if (closedRequests != null) {
                for (RequestVO req : closedRequests) {
                    if (req.getClosedAt() != null) {
                        String time = formatActivityTime(req.getClosedAt(), today, timeFormatter, dateFormatter);
                        activities.add(new DashboardVO.ActivityItem(
                                time,
                                "需求单 #" + req.getId() + " 已完成",
                                "REQUEST",
                                req.getClosedAt()));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Load closed requests for activities failed", e);
        }

        if (deliveringTasks != null) {
            for (DeliveryTaskVO task : deliveringTasks) {
                if (task.getStartedAt() != null) {
                    String time = formatActivityTime(task.getStartedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(
                            time,
                            "任务 #" + task.getRequestId() + " 正在配送",
                            "DELIVERY",
                            task.getStartedAt()));
                }
            }
        }

        if (openWarnings != null) {
            for (WarningVO warning : openWarnings) {
                if (warning.getCreatedAt() != null) {
                    String time = formatActivityTime(warning.getCreatedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(
                            time,
                            "触发预警: " + warning.getMessage(),
                            "WARNING",
                            warning.getCreatedAt()));
                }
            }
        }

        activities.sort(Comparator.comparing(DashboardVO.ActivityItem::getSortTime,
                Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return activities.size() > 10 ? activities.subList(0, 10) : activities;
    }

    private String formatActivityTime(LocalDateTime dateTime, LocalDateTime today,
            DateTimeFormatter timeFormatter, DateTimeFormatter dateFormatter) {
        if (dateTime.toLocalDate().equals(today.toLocalDate())) {
            return dateTime.format(timeFormatter);
        }
        if (dateTime.toLocalDate().equals(today.toLocalDate().minusDays(1))) {
            return "昨天 " + dateTime.format(timeFormatter);
        }
        return dateTime.format(dateFormatter);
    }

    private List<DeliveryTaskVO> findDeliveringTasksSafe() {
        try {
            List<DeliveryTaskVO> tasks = deliveryMapper.findAll("STARTED", null);
            return tasks != null ? tasks : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Load delivering tasks failed, fallback to empty list", e);
            return new ArrayList<>();
        }
    }

    private List<WarningVO> findOpenWarningsSafe() {
        try {
            List<WarningVO> warnings = warningMapper.findAll("OPEN", null);
            return warnings != null ? warnings : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Load open warnings failed, fallback to empty list", e);
            return new ArrayList<>();
        }
    }

    private int toInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }
}
