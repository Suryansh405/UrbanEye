package com.urbaneye.complaint.dto;

import java.time.LocalDateTime;

import com.urbaneye.complaint.enums.ReportStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintReportResponse {

    private Long id;

    private Long complaintId;

    private String complaintTitle;

    private Long reportedBy;

    private String reason;

    private ReportStatus status;

    private Long reviewedBy;

    private String adminRemark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}