package com.urbaneye.complaint.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.ComplaintHistory;

public interface ComplaintHistoryRepository
        extends JpaRepository<ComplaintHistory, Long> {

    List<ComplaintHistory> findByComplaint_IdOrderByCreatedAtAsc(
            Long complaintId);
}