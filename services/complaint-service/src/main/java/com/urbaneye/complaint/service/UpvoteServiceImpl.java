package com.urbaneye.complaint.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.complaint.dto.UpvoteResponse;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.entities.Upvote;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.Priority;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.exception.ResourceAlreadyExistsException;
import com.urbaneye.complaint.exception.ResourceNotFoundException;
import com.urbaneye.complaint.repository.ComplaintRepository;
import com.urbaneye.complaint.repository.UpvoteRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UpvoteServiceImpl implements UpvoteService {

    private final UpvoteRepository upvoteRepository;

    private final ComplaintRepository complaintRepository;

    @Override
    public UpvoteResponse addUpvote(
            Long complaintId, Long userId) {

        Complaint complaint = getEligibleComplaint(complaintId);

        if (upvoteRepository.existsByUserIdAndComplaint_Id(
                userId, complaintId)) {

            throw new ResourceAlreadyExistsException(
                    "You have already upvoted this complaint");
        }

        Upvote upvote = new Upvote();

        upvote.setUserId(userId);
        upvote.setComplaint(complaint);

        upvoteRepository.saveAndFlush(upvote);

        return updatePriority(complaint, true);
    }

    @Override
    public UpvoteResponse removeUpvote(
            Long complaintId, Long userId) {

        Complaint complaint = getEligibleComplaint(complaintId);

        Upvote upvote = upvoteRepository
                .findByUserIdAndComplaint_Id(
                        userId, complaintId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Upvote not found"));

        upvoteRepository.delete(upvote);
        upvoteRepository.flush();

        return updatePriority(complaint, false);
    }

    private Complaint getEligibleComplaint(
            Long complaintId) {

        Complaint complaint = complaintRepository
                .findVisibleComplaintForUpdate(complaintId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));

        if (complaint.getStatus() != ComplaintStatus.ACCEPTED
                && complaint.getStatus()
                    != ComplaintStatus.IN_PROGRESS) {

            throw new BadRequestException(
                    "Voting is unavailable for this complaint");
        }

        return complaint;
    }

    private UpvoteResponse updatePriority(
            Complaint complaint,
            boolean upvoted) {

        long count = upvoteRepository
                .countByComplaint_Id(complaint.getId());

        Priority priority = calculatePriority(count);

        complaint.setPriority(priority);

        return new UpvoteResponse(
                complaint.getId(),
                count,
                priority,
                upvoted);
    }

    private Priority calculatePriority(long count) {

        if (count >= 50) {
            return Priority.URGENT;
        }

        if (count >= 25) {
            return Priority.HIGH;
        }

        if (count >= 10) {
            return Priority.MEDIUM;
        }

        return Priority.LOW;
    }
}