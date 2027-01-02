package com.urbaneye.complaint.service;

import com.urbaneye.complaint.dto.ComplaintReportRequest;
import com.urbaneye.complaint.dto.ComplaintReportResponse;

public interface ComplaintReportService {

    ComplaintReportResponse reportByCitizen(
            Long complaintId,
            Long userId,
            ComplaintReportRequest request);

    ComplaintReportResponse reportByEmployee(
            Long complaintId,
            Long employeeId,
            ComplaintReportRequest request);
}