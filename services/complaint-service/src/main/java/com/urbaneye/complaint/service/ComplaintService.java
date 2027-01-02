package com.urbaneye.complaint.service;

import java.util.List;

import com.urbaneye.complaint.dto.ComplaintRequest;
import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.dto.ComplaintUpdateRequest;

public interface ComplaintService {

    ComplaintResponse registerComplaint(
            ComplaintRequest request,
            Long userId,
            Long employeeId,
            int dailyLimit);

    List<ComplaintResponse> getMyComplaints(
            Long userId);

    ComplaintResponse getComplaintById(
            Long complaintId,
            Long userId);

    ComplaintResponse updateComplaint(
            Long complaintId,
            Long userId,
            Long employeeId,
            ComplaintUpdateRequest request);

    void withdrawComplaint(
            Long complaintId,
            Long userId);
}