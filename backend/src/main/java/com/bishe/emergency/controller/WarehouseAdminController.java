package com.bishe.emergency.controller;

import com.bishe.emergency.common.PageResult;
import com.bishe.emergency.common.Result;
import com.bishe.emergency.common.annotation.Log;
import com.bishe.emergency.domain.dto.WarehouseDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.service.WarehouseService;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Warehouse and location management controller.
 */
@Tag(name = "Admin Warehouses")
@RestController
@RequestMapping("/api/admin/warehouses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class WarehouseAdminController {

    private final WarehouseService warehouseService;

    @Operation(summary = "List warehouses")
    @GetMapping
    public Result<PageResult<Warehouse>> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Warehouse> list = warehouseService.getAllWarehouses();
        return Result.success(PageResult.of(list));
    }

    @Operation(summary = "Save warehouse")
    @PostMapping
    @Log("Save warehouse")
    public Result<Void> save(@RequestBody @Valid WarehouseDTO dto) {
        warehouseService.saveWarehouse(dto);
        return Result.success();
    }

    @Operation(summary = "Disable warehouse")
    @DeleteMapping("/{id}")
    @Log("Disable warehouse")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return Result.success();
    }

    @Operation(summary = "List locations")
    @GetMapping("/locations")
    public Result<List<Location>> locationList() {
        return Result.success(warehouseService.getAllLocations());
    }

    @Operation(summary = "Save location")
    @PostMapping("/locations")
    @Log("Save location")
    public Result<Void> saveLocation(@RequestBody Location location) {
        warehouseService.saveLocation(location);
        return Result.success();
    }

    @Operation(summary = "Delete location")
    @DeleteMapping("/locations/{id}")
    @Log("Delete location")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        warehouseService.deleteLocation(id);
        return Result.success();
    }
}
