package com.urbaneye.user.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;
import com.urbaneye.user.dto.DepartmentResponse;
import com.urbaneye.user.service.DepartmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department Management")
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    @Operation(summary = "Get all active departments")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>>
            getAllActiveDepartments() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Departments retrieved successfully",
                        departmentService.getAllActiveDepartments()));
    }

    @GetMapping("/region/{regionId}")
    @Operation(summary = "Get available departments by region")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>>
            getDepartmentsByRegion(
                    @PathVariable Long regionId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Available departments retrieved successfully",
                        departmentService
                            .getDepartmentsByRegion(regionId)));
    }
}