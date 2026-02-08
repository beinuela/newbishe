package com.bishe.emergency.controller;

import com.bishe.emergency.common.Result;
import com.bishe.emergency.domain.entity.Location;
import com.bishe.emergency.mapper.LocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 地点接口
 */
@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationMapper locationMapper;

    @GetMapping("/requester")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<List<Location>> requesterLocations() {
        return Result.success(locationMapper.findRequesterLocations());
    }
}
