package com.urbaneye.complaint.dto;

import java.time.LocalDateTime;

import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.Priority;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintResponse {

    private Long id;

    private String title;

    private String description;

    private String address;

    private String imageUrl;

    private Long departmentId;

    private Long regionId;

    private ComplaintStatus status;

    private Priority priority;

    private long upvoteCount;

    private String rejectionReason;

    private String correctionReason;

    private String resolutionDescription;

    private String resolutionImageUrl;

    private LocalDateTime resolvedAt;

    private Long previousComplaintId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}