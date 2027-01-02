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
public class PublicComplaintResponse {

    private Long id;

    private String title;

    private String description;

    private String imageUrl;

    private Long departmentId;

    private String departmentName;

    private Long regionId;

    private String regionName;

    private ComplaintStatus status;

    private Priority priority;

    private long upvoteCount;

    private boolean upvotedByCurrentUser;

    private String resolutionDescription;

    private String resolutionImageUrl;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;
}