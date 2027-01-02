package com.urbaneye.complaint.service;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.complaint.dto.ComplaintReportRequest;
import com.urbaneye.complaint.dto.ComplaintReportResponse;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.entities.ComplaintReport;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.ReportStatus;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.exception.ResourceAlreadyExistsException;
import com.urbaneye.complaint.exception.ResourceNotFoundException;
import com.urbaneye.complaint.repository.ComplaintReportRepository;
import com.urbaneye.complaint.repository.ComplaintRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class ComplaintReportServiceImpl
        implements ComplaintReportService {

    private final ComplaintRepository complaintRepository;

    private final ComplaintReportRepository
            complaintReportRepository;

    private final ModelMapper modelMapper;

    @Override
    public ComplaintReportResponse reportByCitizen(
            Long complaintId,
            Long userId,
            ComplaintReportRequest request) {

        Complaint complaint =
                findReportableComplaint(complaintId);

        ComplaintStatus status = complaint.getStatus();

        if (status != ComplaintStatus.ACCEPTED
                && status != ComplaintStatus.IN_PROGRESS
                && status != ComplaintStatus.RESOLVED) {

            throw new BadRequestException(
                    "Only public complaints can be reported");
        }

        if (complaint.getUserId().equals(userId)) {

            throw new BadRequestException(
                    "You cannot report your own complaint");
        }

        return saveReport(complaint, userId, request);
    }

    @Override
    public ComplaintReportResponse reportByEmployee(
            Long complaintId,
            Long employeeId,
            ComplaintReportRequest request) {

        Complaint complaint =
                findReportableComplaint(complaintId);

        if (!employeeId.equals(complaint.getEmployeeId())) {

            throw new ResourceNotFoundException(
                    "Assigned complaint not found");
        }

        return saveReport(complaint, employeeId, request);
    }

    private Complaint findReportableComplaint(
            Long complaintId) {

        return complaintRepository
                .findReportableComplaintForUpdate(complaintId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));
    }

    private ComplaintReportResponse saveReport(
            Complaint complaint,
            Long reportedBy,
            ComplaintReportRequest request) {

        if (complaintReportRepository
                .existsByReportedByAndComplaint_Id(
                        reportedBy, complaint.getId())) {

            throw new ResourceAlreadyExistsException(
                    "You have already reported this complaint");
        }

        ComplaintReport report = new ComplaintReport();

        report.setComplaint(complaint);
        report.setReportedBy(reportedBy);
        report.setReason(request.getReason().trim());
        report.setStatus(ReportStatus.PENDING);

        ComplaintReport savedReport =
                complaintReportRepository.save(report);

        ComplaintReportResponse response =
                modelMapper.map(
                        savedReport,
                        ComplaintReportResponse.class);

        response.setComplaintId(complaint.getId());
        response.setComplaintTitle(complaint.getTitle());

        return response;
    }
}