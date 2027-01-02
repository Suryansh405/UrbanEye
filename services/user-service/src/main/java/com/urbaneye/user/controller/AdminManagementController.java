package com.urbaneye.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;
import com.urbaneye.user.dto.DepartmentRequest;
import com.urbaneye.user.dto.DepartmentResponse;
import com.urbaneye.user.dto.RegionRequest;
import com.urbaneye.user.dto.RegionResponse;
import com.urbaneye.user.service.AdminManagementService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Region and Department Management")
public class AdminManagementController {

    private final AdminManagementService adminManagementService;

    @PostMapping("/regions")
    public ResponseEntity<ApiResponse<RegionResponse>>
            addRegion(@Valid @RequestBody RegionRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Region created successfully",
                        adminManagementService.addRegion(request)));
    }

    @GetMapping("/regions")
    public ResponseEntity<ApiResponse<List<RegionResponse>>>
            getAllRegions() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All regions retrieved successfully",
                        adminManagementService.getAllRegions()));
    }

    @PutMapping("/regions/{id}")
    public ResponseEntity<ApiResponse<RegionResponse>>
            updateRegion(
                    @PathVariable Long id,
                    @Valid @RequestBody RegionRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Region updated successfully",
                        adminManagementService.updateRegion(
                                id, request)));
    }

    @PatchMapping("/regions/{id}/status")
    public ResponseEntity<ApiResponse<Void>>
            updateRegionStatus(
                    @PathVariable Long id,
                    @RequestParam boolean active) {

        adminManagementService.updateRegionStatus(id, active);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Region status updated successfully"));
    }

    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<DepartmentResponse>>
            addDepartment(
                    @Valid @RequestBody DepartmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Department created successfully",
                        adminManagementService.addDepartment(
                                request)));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>>
            getAllDepartments() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All departments retrieved successfully",
                        adminManagementService.getAllDepartments()));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>>
            updateDepartment(
                    @PathVariable Long id,
                    @Valid @RequestBody DepartmentRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Department updated successfully",
                        adminManagementService.updateDepartment(
                                id, request)));
    }

    @PatchMapping("/departments/{id}/status")
    public ResponseEntity<ApiResponse<Void>>
            updateDepartmentStatus(
                    @PathVariable Long id,
                    @RequestParam boolean active) {

        adminManagementService.updateDepartmentStatus(
                id, active);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Department status updated successfully"));
    }
}