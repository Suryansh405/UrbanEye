package com.urbaneye.complaint.service;

import com.urbaneye.complaint.dto.ComplaintRequest;
import com.urbaneye.complaint.dto.ComplaintResponse;

public interface ComplaintService {

    ComplaintResponse registerComplaint(
            ComplaintRequest request,
            Long userId,
            Long employeeId,
            int dailyLimit);
}