package com.urbaneye.complaint.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.Feedback;

public interface FeedbackRepository
        extends JpaRepository<Feedback, Long> {

    boolean existsByComplaint_Id(Long complaintId);

    Optional<Feedback> findByComplaint_Id(Long complaintId);
}