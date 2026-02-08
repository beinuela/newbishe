package com.bishe.emergency.service;

import com.bishe.emergency.domain.dto.WarehouseDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;

import java.util.List;

/**
 * 浠撳簱绠＄悊鏈嶅姟鎺ュ彛
 */
public interface WarehouseService {

    List<Warehouse> getAllWarehouses();

    Warehouse getWarehouseById(Long id);

    void saveWarehouse(WarehouseDTO dto);

    void deleteWarehouse(Long id);

    // 鍦扮偣绠＄悊
    List<Location> getAllLocations();

    void saveLocation(Location location);

    void deleteLocation(Long id);
}
