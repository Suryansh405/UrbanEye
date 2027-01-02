package com.urbaneye.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;
import com.urbaneye.user.dto.CitizenResponse;
import com.urbaneye.user.dto.PageResponse;
import com.urbaneye.user.service.CitizenManagementService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/citizens")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Citizen Management")
public class CitizenManagementController {

    private final CitizenManagementService
            citizenManagementService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CitizenResponse>>>
            getCitizens(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Citizens retrieved successfully",
                        citizenManagementService
                                .getCitizens(page, size)));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<CitizenResponse>>
            getCitizenById(@PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Citizen retrieved successfully",
                        citizenManagementService
                                .getCitizenById(userId)));
    }

    @PatchMapping("/{userId}/suspend")
    public ResponseEntity<ApiResponse<CitizenResponse>>
            suspendCitizen(@PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Citizen suspended successfully",
                        citizenManagementService
                                .suspendCitizen(userId)));
    }

    @PatchMapping("/{userId}/reactivate")
    public ResponseEntity<ApiResponse<CitizenResponse>>
            reactivateCitizen(@PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Citizen reactivated successfully",
                        citizenManagementService
                                .reactivateCitizen(userId)));
    }
}