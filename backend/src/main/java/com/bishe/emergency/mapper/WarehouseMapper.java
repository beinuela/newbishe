package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 浠撳簱Mapper
 */
@Mapper
public interface WarehouseMapper {

    List<Warehouse> findAll();

    Warehouse findById(@Param("id") Long id);

    int insert(Warehouse warehouse);

    int update(Warehouse warehouse);

    int deleteById(@Param("id") Long id);

    int countByLocationId(@Param("locationId") Long locationId);

    // 鍦扮偣
    List<Location> findAllLocations();

    Location findLocationById(@Param("id") Long id);

    int insertLocation(Location location);

    int updateLocation(Location location);

    int deleteLocationById(@Param("id") Long id);

    Location findLocationByWarehouseId(@Param("warehouseId") Long warehouseId);
}
