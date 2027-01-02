package com.urbaneye.complaint.service;

import com.urbaneye.complaint.dto.PageResponse;
import com.urbaneye.complaint.dto.PublicComplaintResponse;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.FeedSort;

public interface ComplaintFeedService {

    PageResponse<PublicComplaintResponse> getPublicFeed(
            Long userId,
            Long regionId,
            Long departmentId,
            ComplaintStatus status,
            FeedSort sort,
            int page,
            int size);
}