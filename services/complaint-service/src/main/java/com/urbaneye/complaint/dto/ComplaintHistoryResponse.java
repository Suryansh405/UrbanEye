package com.urbaneye.complaint.dto;

import java.time.LocalDateTime;

import com.urbaneye.complaint.enums.ComplaintStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintHistoryResponse {

    private Long id;

    private Long complaintId;

    private ComplaintStatus previousStatus;

    private ComplaintStatus newStatus;

    private String reason;

    private LocalDateTime createdAt;
}