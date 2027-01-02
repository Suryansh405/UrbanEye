package com.urbaneye.complaint.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.UpvoteResponse;
import com.urbaneye.complaint.service.UpvoteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/complaints")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Complaint Upvotes - Local Testing")
public class UpvoteDemoController {

    private final UpvoteService upvoteService;

    private static final Long USER_ID = 101L;

    @PostMapping("/{complaintId}/upvote")
    @Operation(summary = "Upvote a complaint")
    public ResponseEntity<ApiResponse<UpvoteResponse>>
            addUpvote(@PathVariable Long complaintId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint upvoted successfully",
                        upvoteService.addUpvote(
                                complaintId, USER_ID)));
    }

    @DeleteMapping("/{complaintId}/upvote")
    @Operation(summary = "Remove complaint upvote")
    public ResponseEntity<ApiResponse<UpvoteResponse>>
            removeUpvote(@PathVariable Long complaintId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Upvote removed successfully",
                        upvoteService.removeUpvote(
                                complaintId, USER_ID)));
    }
}