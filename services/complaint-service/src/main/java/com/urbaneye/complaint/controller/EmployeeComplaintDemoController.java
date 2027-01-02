package com.urbaneye.complaint.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.dto.ComplaintStatusRequest;
import com.urbaneye.complaint.service.EmployeeComplaintService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/employee/complaints")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Employee Complaint Management - Local Testing")
public class EmployeeComplaintDemoController {

    private final EmployeeComplaintService
            employeeComplaintService;

    private static final Long EMPLOYEE_ID = 201L;

    @GetMapping
    @Operation(summary = "Get assigned complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>>
            getAssignedComplaints() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Assigned complaints retrieved successfully",
                        employeeComplaintService
                                .getAssignedComplaints(EMPLOYEE_ID)));
    }

    @PutMapping(
        value = "/{complaintId}/status",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Update complaint status")
    public ResponseEntity<ApiResponse<ComplaintResponse>>
            updateComplaintStatus(
                    @PathVariable Long complaintId,
                    @Valid @ModelAttribute
                    ComplaintStatusRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaint status updated successfully",
                        employeeComplaintService
                                .updateComplaintStatus(
                                        complaintId,
                                        EMPLOYEE_ID,
                                        request)));
    }
}