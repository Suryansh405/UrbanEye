package com.urbaneye.complaint.dto;

import com.urbaneye.complaint.enums.Priority;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpvoteResponse {

    private Long complaintId;

    private long upvoteCount;

    private Priority priority;

    private boolean upvoted;
}