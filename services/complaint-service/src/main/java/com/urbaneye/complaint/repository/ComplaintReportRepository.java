package com.urbaneye.complaint.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.ComplaintReport;
import com.urbaneye.complaint.enums.ReportStatus;

public interface ComplaintReportRepository
        extends JpaRepository<ComplaintReport, Long> {

    List<ComplaintReport> findByStatus(ReportStatus status);

    boolean existsByReportedByAndComplaint_Id(
            Long reportedBy,
            Long complaintId);
}