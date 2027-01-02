package com.urbaneye.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;
import com.urbaneye.user.dto.EmployeeRequest;
import com.urbaneye.user.dto.EmployeeResponse;
import com.urbaneye.user.service.EmployeeService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/employees")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Employee Management")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>>
            createEmployee(
                    @Valid @RequestBody EmployeeRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Employee created successfully",
                        employeeService.createEmployee(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>>
            getAllEmployees() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employees retrieved successfully",
                        employeeService.getAllEmployees()));
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeResponse>>
            getEmployeeById(
                    @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employee retrieved successfully",
                        employeeService.getEmployeeById(
                                employeeId)));
    }

    @PatchMapping("/{employeeId}/status")
    public ResponseEntity<ApiResponse<Void>>
            updateEmployeeStatus(
                    @PathVariable Long employeeId,
                    @RequestParam boolean active) {

        employeeService.updateEmployeeStatus(
                employeeId, active);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employee status updated successfully"));
    }
}