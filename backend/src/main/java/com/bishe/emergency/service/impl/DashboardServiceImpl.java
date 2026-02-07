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
 * 仪表板服务实现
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

        // 1. 待处理需求数（待审批状态）
        List<RequestVO> pendingRequests = requestMapper.findByStatus("SUBMITTED");
        vo.setPendingRequests(pendingRequests != null ? pendingRequests.size() : 0);

        // 2. 库存总量
        Integer totalStock = stockMapper.getTotalStock();
        vo.setTotalStock(totalStock != null ? totalStock : 0);

        // 3. 配送中任务数
        List<com.bishe.emergency.domain.vo.DeliveryTaskVO> deliveringTasks = deliveryMapper.findAll("STARTED", null);
        vo.setDeliveringTasks(deliveringTasks != null ? deliveringTasks.size() : 0);

        // 4. 活跃预警数
        List<WarningVO> openWarnings = warningMapper.findAll("OPEN", null);
        vo.setOpenWarnings(openWarnings != null ? openWarnings.size() : 0);

        // 5. 最新动态
        vo.setActivities(getRecentActivities());

        // 6. 需求趋势（真实数据：最近7天）
        vo.setRequestTrend(getRealTrend());

        // 7. 物资分布（真实数据）
        vo.setCategoryDistribution(statisticsMapper.findCategoryDistribution());

        return vo;
    }

    /**
     * 获取真实趋势数据
     */
    private List<DashboardVO.TrendItem> getRealTrend() {
        List<Map<String, Object>> trendData = statisticsMapper.findDailyTrend(7);
        List<DashboardVO.TrendItem> result = new ArrayList<>();

        // 转换格式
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
     * 获取最新动态
     */
    private List<DashboardVO.ActivityItem> getRecentActivities() {
        List<DashboardVO.ActivityItem> activities = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime today = now.toLocalDate().atStartOfDay();

        // 最近关闭的需求
        List<RequestVO> closedRequests = requestMapper.findByStatus("CLOSED");
        if (closedRequests != null) {
            for (RequestVO req : closedRequests) {
                if (req.getClosedAt() != null) {
                    String time = formatActivityTime(req.getClosedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(time, "需求单 #" + req.getId() + " 已完成", "REQUEST",
                            req.getClosedAt()));
                }
            }
        }

        // 配送中
        List<com.bishe.emergency.domain.vo.DeliveryTaskVO> deliveringTasks = deliveryMapper.findAll("STARTED", null);
        if (deliveringTasks != null) {
            for (com.bishe.emergency.domain.vo.DeliveryTaskVO task : deliveringTasks) {
                if (task.getStartedAt() != null) {
                    String time = formatActivityTime(task.getStartedAt(), today, timeFormatter, dateFormatter);
                    activities.add(new DashboardVO.ActivityItem(time, "任务 #" + task.getRequestId() + " 正在配送",
                            "DELIVERY", task.getStartedAt()));
                }
            }
        }

        // 预警
        List<WarningVO> openWarnings = warningMapper.findAll("OPEN", null);
        if (openWarnings != null) {
            for (WarningVO w : openWarnings) {
                String time = formatActivityTime(w.getCreatedAt(), today, timeFormatter, dateFormatter);
                activities.add(new DashboardVO.ActivityItem(time, "引发预警: " + w.getMessage(), "WARNING",
                        w.getCreatedAt()));
            }
        }

        activities.sort((a, b) -> b.getSortTime().compareTo(a.getSortTime()));
        return activities.size() > 10 ? activities.subList(0, 10) : activities;
    }

    /**
     * 格式化活动时间
     */
    private String formatActivityTime(LocalDateTime dateTime, LocalDateTime today,
            DateTimeFormatter timeFormatter, DateTimeFormatter dateFormatter) {
        if (dateTime.toLocalDate().equals(today.toLocalDate())) {
            return dateTime.format(timeFormatter);
        } else if (dateTime.toLocalDate().equals(today.toLocalDate().minusDays(1))) {
            return "昨天 " + dateTime.format(timeFormatter);
        } else {
            return dateTime.format(dateFormatter);
        }
    }
}
