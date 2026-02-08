package com.bishe.emergency.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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
 * 鍦扮偣鎺ュ彛
 */
@Tag(name = "LocationController")
@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationMapper locationMapper;

    @Operation(summary = "requesterLocations")
    @GetMapping("/requester")
    @PreAuthorize("hasRole('REQUESTER')")
    public Result<List<Location>> requesterLocations() {
        return Result.success(locationMapper.findRequesterLocations());
    }
}



