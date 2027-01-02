package com.urbaneye.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.user.dto.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Service Status")
public class ServiceStatusController {

    @GetMapping("/status")
    @Operation(summary = "Check User Service status")
    public ResponseEntity<ApiResponse<Void>> getStatus() {

        return ResponseEntity.ok(
                ApiResponse.success("User Service is running"));
    }
}