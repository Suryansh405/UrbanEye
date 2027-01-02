package com.urbaneye.complaint.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.complaint.dto.ComplaintHistoryResponse;
import com.urbaneye.complaint.dto.FeedbackRequest;
import com.urbaneye.complaint.dto.FeedbackResponse;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.entities.Feedback;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.exception.ResourceAlreadyExistsException;
import com.urbaneye.complaint.exception.ResourceNotFoundException;
import com.urbaneye.complaint.repository.ComplaintHistoryRepository;
import com.urbaneye.complaint.repository.ComplaintRepository;
import com.urbaneye.complaint.repository.FeedbackRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    private final ComplaintRepository complaintRepository;

    private final ComplaintHistoryRepository
            complaintHistoryRepository;

    private final ModelMapper modelMapper;

    @Override
    public FeedbackResponse submitFeedback(
            Long complaintId,
            Long userId,
            FeedbackRequest request) {

        Complaint complaint = complaintRepository
                .findOwnedComplaintForUpdate(
                        complaintId, userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));

        if (complaint.getStatus()
                != ComplaintStatus.RESOLVED) {

            throw new BadRequestException(
                    "Feedback is allowed only for resolved complaints");
        }

        if (feedbackRepository
                .existsByComplaint_Id(complaintId)) {

            throw new ResourceAlreadyExistsException(
                    "Feedback already submitted");
        }

        Feedback feedback = new Feedback();

        feedback.setComplaint(complaint);
        feedback.setUserId(userId);
        feedback.setRating(request.getRating());
        feedback.setComments(request.getComments());

        feedback.setResolutionConfirmed(
                request.getResolutionConfirmed());

        Feedback savedFeedback =
                feedbackRepository.save(feedback);

        return mapToResponse(savedFeedback);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse getFeedback(
            Long complaintId,
            Long userId) {

        getOwnedComplaint(complaintId, userId);

        Feedback feedback = feedbackRepository
                .findByComplaint_Id(complaintId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Feedback not found"));

        return mapToResponse(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintHistoryResponse> getComplaintHistory(
            Long complaintId,
            Long userId) {

        getOwnedComplaint(complaintId, userId);

        return complaintHistoryRepository
                .findByComplaint_IdOrderByCreatedAtAsc(
                        complaintId)
                .stream()
                .map(history -> {

                    ComplaintHistoryResponse response =
                            modelMapper.map(
                                    history,
                                    ComplaintHistoryResponse.class);

                    response.setComplaintId(complaintId);

                    return response;

                }).toList();
    }

    private Complaint getOwnedComplaint(
            Long complaintId,
            Long userId) {

        return complaintRepository
                .findByIdAndUserIdAndWithdrawnFalse(
                        complaintId, userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));
    }

    private FeedbackResponse mapToResponse(
            Feedback feedback) {

        FeedbackResponse response =
                modelMapper.map(
                        feedback, FeedbackResponse.class);

        response.setComplaintId(
                feedback.getComplaint().getId());

        return response;
    }
}