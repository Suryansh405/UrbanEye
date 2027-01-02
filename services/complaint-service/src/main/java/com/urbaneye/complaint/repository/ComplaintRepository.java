package com.urbaneye.complaint.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.enums.ComplaintStatus;

public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    List<Complaint> findByUserIdOrderByCreatedAtDesc(
            Long userId);

    List<Complaint> findByEmployeeIdAndWithdrawnFalse(
            Long employeeId);

    List<Complaint> findByEmployeeIdAndStatusAndWithdrawnFalse(
            Long employeeId,
            ComplaintStatus status);

    long countByUserIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            Long userId,
            LocalDateTime start,
            LocalDateTime end);
}