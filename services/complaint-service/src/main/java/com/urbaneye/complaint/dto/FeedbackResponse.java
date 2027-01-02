package com.urbaneye.complaint.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FeedbackResponse {

    private Long id;

    private Long complaintId;

    private int rating;

    private String comments;

    private boolean resolutionConfirmed;

    private LocalDateTime createdAt;
}