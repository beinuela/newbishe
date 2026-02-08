package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VehicleMapper {

    Vehicle findById(@Param("id") Long id);

    Vehicle findAvailableForLoad(@Param("warehouseId") Long warehouseId, @Param("requiredLoad") Integer requiredLoad);

    List<Vehicle> findByWarehouse(@Param("warehouseId") Long warehouseId);
}
