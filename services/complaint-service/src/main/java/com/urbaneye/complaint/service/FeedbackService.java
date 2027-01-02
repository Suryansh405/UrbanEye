package com.urbaneye.complaint.service;

import java.util.List;

import com.urbaneye.complaint.dto.ComplaintHistoryResponse;
import com.urbaneye.complaint.dto.FeedbackRequest;
import com.urbaneye.complaint.dto.FeedbackResponse;

public interface FeedbackService {

    FeedbackResponse submitFeedback(
            Long complaintId,
            Long userId,
            FeedbackRequest request);

    FeedbackResponse getFeedback(
            Long complaintId,
            Long userId);

    List<ComplaintHistoryResponse> getComplaintHistory(
            Long complaintId,
            Long userId);
}