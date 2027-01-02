package com.urbaneye.complaint.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.ComplaintReportRequest;
import com.urbaneye.complaint.dto.ComplaintReportResponse;
import com.urbaneye.complaint.service.ComplaintReportService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Complaint Reporting - Local Demo")
public class ComplaintReportDemoController {

    private static final Long USER_ID = 102L;

    private static final Long EMPLOYEE_ID = 201L;

    private final ComplaintReportService
            complaintReportService;

    @PostMapping("/complaints/{complaintId}/reports")
    public ResponseEntity<ApiResponse<ComplaintReportResponse>>
            reportByCitizen(
                    @PathVariable Long complaintId,
                    @Valid @RequestBody ComplaintReportRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint reported successfully",
                        complaintReportService.reportByCitizen(
                                complaintId,
                                USER_ID,
                                request)));
    }

    @PostMapping("/employee/complaints/{complaintId}/reports")
    public ResponseEntity<ApiResponse<ComplaintReportResponse>>
            reportByEmployee(
                    @PathVariable Long complaintId,
                    @Valid @RequestBody ComplaintReportRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint reported to administrator",
                        complaintReportService.reportByEmployee(
                                complaintId,
                                EMPLOYEE_ID,
                                request)));
    }
}