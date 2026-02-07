package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.dto.WarehouseDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.bishe.emergency.common.annotation.Log;
import javax.validation.Valid;
import java.util.List;

/**
 * 仓库及地点管理控制器
 */
@RestController
@RequestMapping("/api/admin/warehouses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class WarehouseAdminController {

    private final WarehouseService warehouseService;

    @GetMapping
    public Result<List<Warehouse>> list() {
        return Result.success(warehouseService.getAllWarehouses());
    }

    @PostMapping
    @Log("保存仓库")
    public Result<Void> save(@RequestBody @Valid WarehouseDTO dto) {
        warehouseService.saveWarehouse(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log("删除仓库")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return Result.success();
    }

    @GetMapping("/locations")
    public Result<List<Location>> locationList() {
        return Result.success(warehouseService.getAllLocations());
    }

    @PostMapping("/locations")
    @Log("保存地点")
    public Result<Void> saveLocation(@RequestBody Location location) {
        warehouseService.saveLocation(location);
        return Result.success();
    }

    @DeleteMapping("/locations/{id}")
    @Log("删除地点")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        warehouseService.deleteLocation(id);
        return Result.success();
    }
}
