package com.urbaneye.user.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;
import com.urbaneye.user.dto.RegionResponse;
import com.urbaneye.user.service.RegionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/regions")
@RequiredArgsConstructor
@Tag(name = "Region Management")
public class RegionController {

    private final RegionService regionService;

    @GetMapping
    @Operation(summary = "Get all active regions")
    public ResponseEntity<ApiResponse<List<RegionResponse>>>
            getAllActiveRegions() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Regions retrieved successfully",
                        regionService.getAllActiveRegions()));
    }
}