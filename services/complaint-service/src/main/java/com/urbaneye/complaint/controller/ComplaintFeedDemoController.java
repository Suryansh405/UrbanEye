package com.urbaneye.complaint.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.urbaneye.complaint.dto.ApiResponse;
import com.urbaneye.complaint.dto.PageResponse;
import com.urbaneye.complaint.dto.PublicComplaintResponse;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.FeedSort;
import com.urbaneye.complaint.service.ComplaintFeedService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/demo/feed")
@RequiredArgsConstructor
@Profile("local-demo")
@Tag(name = "Public Complaint Feed - Local Testing")
public class ComplaintFeedDemoController {

    private final ComplaintFeedService complaintFeedService;

    private static final Long USER_ID = 101L;

    @GetMapping
    @Operation(summary = "Get public complaint feed")
    public ResponseEntity<
            ApiResponse<PageResponse<PublicComplaintResponse>>>
            getPublicFeed(

                @RequestParam(required = false)
                Long regionId,

                @RequestParam(required = false)
                Long departmentId,

                @RequestParam(required = false)
                ComplaintStatus status,

                @RequestParam(defaultValue = "NEWEST")
                FeedSort sort,

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "10")
                int size) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Public complaints retrieved successfully",
                        complaintFeedService.getPublicFeed(
                                USER_ID,
                                regionId,
                                departmentId,
                                status,
                                sort,
                                page,
                                size)));
    }
}