package com.urbaneye.complaint.service;

import com.urbaneye.complaint.dto.UpvoteResponse;

public interface UpvoteService {

    UpvoteResponse addUpvote(
            Long complaintId,
            Long userId);

    UpvoteResponse removeUpvote(
            Long complaintId,
            Long userId);
}