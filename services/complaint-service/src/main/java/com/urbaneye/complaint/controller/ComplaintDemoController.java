package com.urbaneye.complaint.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.ComplaintRequest;
import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.dto.ComplaintUpdateRequest;
import com.urbaneye.complaint.service.ComplaintService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/complaints")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Complaint Management - Local Testing")
public class ComplaintDemoController {

    private final ComplaintService complaintService;

    private static final Long USER_ID = 101L;
    private static final Long EMPLOYEE_ID = 201L;
    private static final int DAILY_LIMIT = 5;

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Register a complaint")
    public ResponseEntity<ApiResponse<ComplaintResponse>>
            registerComplaint(
                    @Valid @ModelAttribute ComplaintRequest request) {

        ComplaintResponse response =
                complaintService.registerComplaint(
                        request,
                        USER_ID,
                        EMPLOYEE_ID,
                        DAILY_LIMIT);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint registered successfully",
                        response));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>>
            getMyComplaints() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaints retrieved successfully",
                        complaintService.getMyComplaints(USER_ID)));
    }

    @GetMapping("/{complaintId}")
    @Operation(summary = "Get complaint by ID")
    public ResponseEntity<ApiResponse<ComplaintResponse>>
            getComplaintById(
                    @PathVariable Long complaintId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaint retrieved successfully",
                        complaintService.getComplaintById(
                                complaintId, USER_ID)));
    }

    @PutMapping(
            value = "/{complaintId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Edit or resubmit complaint")
    public ResponseEntity<ApiResponse<ComplaintResponse>>
            updateComplaint(
                    @PathVariable Long complaintId,
                    @Valid @ModelAttribute
                    ComplaintUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaint updated successfully",
                        complaintService.updateComplaint(
                                complaintId,
                                USER_ID,
                                EMPLOYEE_ID,
                                request)));
    }

    @DeleteMapping("/{complaintId}")
    @Operation(summary = "Withdraw complaint")
    public ResponseEntity<ApiResponse<Void>>
            withdrawComplaint(
                    @PathVariable Long complaintId) {

        complaintService.withdrawComplaint(
                complaintId, USER_ID);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaint withdrawn successfully"));
    }
}