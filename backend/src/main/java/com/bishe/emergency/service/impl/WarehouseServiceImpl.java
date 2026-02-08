package com.bishe.emergency.service.impl;

import com.bishe.emergency.common.BizException;
import com.bishe.emergency.common.ErrorCode;
import com.bishe.emergency.domain.dto.WarehouseDTO;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.domain.entity.Warehouse;
import com.bishe.emergency.mapper.RequestMapper;
import com.bishe.emergency.mapper.WarehouseMapper;
import com.bishe.emergency.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 浠撳簱绠＄悊鏈嶅姟瀹炵幇
 */
@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseMapper warehouseMapper;
    private final RequestMapper requestMapper;

    @Override
    public List<Warehouse> getAllWarehouses() {
        return warehouseMapper.findAll();
    }

    @Override
    public Warehouse getWarehouseById(Long id) {
        return warehouseMapper.findById(id);
    }

    @Override
    @Transactional
    public void saveWarehouse(WarehouseDTO dto) {
        Location location;
        if (dto.getLocationId() != null) {
            location = warehouseMapper.findLocationById(dto.getLocationId());
            location.setAddress(dto.getAddress());
            location.setLatitude(dto.getLatitude());
            location.setLongitude(dto.getLongitude());
            warehouseMapper.updateLocation(location);
        } else {
            location = new Location();
            location.setName(dto.getName() + "鏍″唴鍦板潃");
            location.setType("WAREHOUSE");
            location.setAddress(dto.getAddress());
            location.setLatitude(dto.getLatitude());
            location.setLongitude(dto.getLongitude());
            warehouseMapper.insertLocation(location);
        }

        Warehouse warehouse = new Warehouse();
        warehouse.setId(dto.getId());
        warehouse.setName(dto.getName());
        warehouse.setLocationId(location.getId());
        warehouse.setContactName(dto.getContactName());
        warehouse.setContactPhone(dto.getContactPhone());
        warehouse.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        if (warehouse.getId() != null) {
            warehouseMapper.update(warehouse);
        } else {
            warehouseMapper.insert(warehouse);
        }
    }

    @Override
    public void deleteWarehouse(Long id) {
        warehouseMapper.deleteById(id);
    }

    @Override
    public List<Location> getAllLocations() {
        return warehouseMapper.findAllLocations();
    }

    @Override
    public void saveLocation(Location location) {
        if (location.getId() != null) {
            warehouseMapper.updateLocation(location);
        } else {
            warehouseMapper.insertLocation(location);
        }
    }

    @Override
    public void deleteLocation(Long id) {
        int warehouseRefs = warehouseMapper.countByLocationId(id);
        if (warehouseRefs > 0) {
            throw new BizException(ErrorCode.BIZ_4001, "Location is referenced by warehouse");
        }
        int requestRefs = requestMapper.countByRequesterLocationId(id);
        if (requestRefs > 0) {
            throw new BizException(ErrorCode.BIZ_4001, "Location is referenced by request");
        }
        warehouseMapper.deleteLocationById(id);
    }
}
