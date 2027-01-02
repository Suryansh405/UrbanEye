package com.urbaneye.complaint.service;

import java.util.List;

import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.dto.ComplaintStatusRequest;

public interface EmployeeComplaintService {

    List<ComplaintResponse> getAssignedComplaints(
            Long employeeId);

    ComplaintResponse updateComplaintStatus(
            Long complaintId,
            Long employeeId,
            ComplaintStatusRequest request);
}