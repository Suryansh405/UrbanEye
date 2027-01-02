package com.urbaneye.complaint.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.ComplaintHistoryResponse;
import com.urbaneye.complaint.dto.FeedbackRequest;
import com.urbaneye.complaint.dto.FeedbackResponse;
import com.urbaneye.complaint.service.FeedbackService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/complaints")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Feedback and Complaint History - Local Testing")
public class FeedbackDemoController {

    private final FeedbackService feedbackService;

    private static final Long USER_ID = 101L;

    @PostMapping("/{complaintId}/feedback")
    @Operation(summary = "Submit feedback")
    public ResponseEntity<ApiResponse<FeedbackResponse>>
            submitFeedback(
                    @PathVariable Long complaintId,
                    @Valid @RequestBody FeedbackRequest request) {

        FeedbackResponse response =
                feedbackService.submitFeedback(
                        complaintId,
                        USER_ID,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Feedback submitted successfully",
                        response));
    }

    @GetMapping("/{complaintId}/feedback")
    @Operation(summary = "Get complaint feedback")
    public ResponseEntity<ApiResponse<FeedbackResponse>>
            getFeedback(@PathVariable Long complaintId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Feedback retrieved successfully",
                        feedbackService.getFeedback(
                                complaintId, USER_ID)));
    }

    @GetMapping("/{complaintId}/history")
    @Operation(summary = "Get complaint timeline")
    public ResponseEntity<
            ApiResponse<List<ComplaintHistoryResponse>>>
            getComplaintHistory(
                    @PathVariable Long complaintId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Complaint history retrieved successfully",
                        feedbackService.getComplaintHistory(
                                complaintId, USER_ID)));
    }
}