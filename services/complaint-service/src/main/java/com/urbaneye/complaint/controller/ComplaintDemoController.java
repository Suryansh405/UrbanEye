package com.urbaneye.complaint.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.ComplaintRequest;
import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.service.ComplaintService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/complaints")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Complaint Registration - Local Testing")
public class ComplaintDemoController {

    private final ComplaintService complaintService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Register a test complaint")
    public ResponseEntity<ApiResponse<ComplaintResponse>>
            registerComplaint(
                    @Valid @ModelAttribute ComplaintRequest request) {

        Long testUserId = 101L;
        Long testEmployeeId = 201L;
        int dailyLimit = 5;

        ComplaintResponse response =
                complaintService.registerComplaint(
                        request,
                        testUserId,
                        testEmployeeId,
                        dailyLimit);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint registered successfully",
                        response));
    }
}