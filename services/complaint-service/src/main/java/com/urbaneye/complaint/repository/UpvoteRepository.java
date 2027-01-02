package com.urbaneye.complaint.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.Upvote;

public interface UpvoteRepository
        extends JpaRepository<Upvote, Long> {

    long countByComplaint_Id(Long complaintId);

    boolean existsByUserIdAndComplaint_Id(
            Long userId,
            Long complaintId);

    Optional<Upvote> findByUserIdAndComplaint_Id(
            Long userId,
            Long complaintId);
}