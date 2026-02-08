package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * System dictionaries for frontend labels/tags.
 */
@Tag(name = "System Dict")
@RestController
@RequestMapping("/api/system")
public class SystemDictController {

    @Operation(summary = "Get system dictionaries")
    @GetMapping("/dicts")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, List<Map<String, Object>>>> dicts() {
        Map<String, List<Map<String, Object>>> data = new LinkedHashMap<>();
        data.put("requestStatus", requestStatusDict());
        data.put("deliveryStatus", deliveryStatusDict());
        data.put("warningStatus", warningStatusDict());
        data.put("warningType", warningTypeDict());
        return Result.success(data);
    }

    private List<Map<String, Object>> requestStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(item("DRAFT", "草稿", "info"));
        list.add(item("SUBMITTED", "待审批", "warning"));
        list.add(item("APPROVED", "已通过", "success"));
        list.add(item("REJECTED", "已驳回", "danger"));
        list.add(item("ALLOCATED", "已分配", "warning"));
        list.add(item("PICKING", "配货中", "warning"));
        list.add(item("DELIVERING", "配送中", "warning"));
        list.add(item("DELIVERED", "待签收", "warning"));
        list.add(item("SIGNED", "已签收", "success"));
        list.add(item("CLOSED", "已完成", "success"));
        return list;
    }

    private List<Map<String, Object>> deliveryStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(item("CREATED", "待派单", "info"));
        list.add(item("ASSIGNED", "已派单", "warning"));
        list.add(item("STARTED", "配送中", "warning"));
        list.add(item("DELIVERED", "已送达", "success"));
        list.add(item("SIGNED", "已签收", "success"));
        return list;
    }

    private List<Map<String, Object>> warningStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(item("OPEN", "待处理", "danger"));
        list.add(item("RESOLVED", "已处理", "success"));
        return list;
    }

    private List<Map<String, Object>> warningTypeDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(item("LOW_STOCK", "低库存", "danger"));
        list.add(item("EXPIRE_SOON", "临期", "warning"));
        list.add(item("DEMAND_SURGE", "需求激增", "danger"));
        return list;
    }

    private Map<String, Object> item(String code, String label, String tagType) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("code", code);
        map.put("label", label);
        map.put("tagType", tagType);
        return map;
    }
}
