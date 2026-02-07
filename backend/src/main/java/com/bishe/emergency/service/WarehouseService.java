package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.WarehouseDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;

import java.util.List;

/**
 * 仓库管理服务接口
 */
public interface WarehouseService {

    List<Warehouse> getAllWarehouses();

    Warehouse getWarehouseById(Long id);

    void saveWarehouse(WarehouseDTO dto);

    void deleteWarehouse(Long id);

    // 地点管理
    List<Location> getAllLocations();

    void saveLocation(Location location);

    void deleteLocation(Long id);
}
