package com.urbaneye.complaint.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.dto.ComplaintStatusRequest;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.entities.ComplaintHistory;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.exception.ResourceNotFoundException;
import com.urbaneye.complaint.repository.ComplaintHistoryRepository;
import com.urbaneye.complaint.repository.ComplaintRepository;
import com.urbaneye.complaint.repository.UpvoteRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class EmployeeComplaintServiceImpl
        implements EmployeeComplaintService {

    private final ComplaintRepository complaintRepository;

    private final ComplaintHistoryRepository
            complaintHistoryRepository;

    private final UpvoteRepository upvoteRepository;

    private final ImageStorageService imageStorageService;

    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAssignedComplaints(
            Long employeeId) {

        return complaintRepository
                .findByEmployeeIdAndWithdrawnFalseAndHiddenFalseOrderByCreatedAtDesc(
                        employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ComplaintResponse updateComplaintStatus(
            Long complaintId,
            Long employeeId,
            ComplaintStatusRequest request) {

        Complaint complaint = complaintRepository
                .findAssignedComplaintForUpdate(
                        complaintId, employeeId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Assigned complaint not found"));

        ComplaintStatus previousStatus = complaint.getStatus();

        ComplaintStatus newStatus = request.getStatus();

        validateTransition(previousStatus, newStatus);

        String reason = null;

        switch (newStatus) {

            case ACCEPTED -> {
                reason = "Complaint accepted";
            }

            case REJECTED -> {

                validateReason(request.getReason());

                reason = request.getReason().trim();

                complaint.setRejectionReason(reason);
            }

            case CORRECTION_REQUIRED -> {

                validateReason(request.getReason());

                reason = request.getReason().trim();

                complaint.setCorrectionReason(reason);
            }

            case IN_PROGRESS -> {
                reason = "Resolution work started";
            }

            case RESOLVED -> {

                if (request.getResolutionDescription() == null
                        || request.getResolutionDescription()
                            .isBlank()) {

                    throw new BadRequestException(
                            "Resolution description is required");
                }

                if (request.getResolutionImage() == null
                        || request.getResolutionImage()
                            .isEmpty()) {

                    throw new BadRequestException(
                            "Resolution image is required");
                }

                String filename = imageStorageService
                        .saveImage(request.getResolutionImage());

                TransactionSynchronizationManager
                        .registerSynchronization(
                            new TransactionSynchronization() {

                                @Override
                                public void afterCompletion(
                                        int status) {

                                    if (status == STATUS_ROLLED_BACK) {
                                        imageStorageService
                                                .deleteImage(filename);
                                    }
                                }
                            });

                complaint.setResolutionImageUrl(filename);

                complaint.setResolutionDescription(
                        request.getResolutionDescription().trim());

                complaint.setResolvedAt(LocalDateTime.now());

                reason = "Complaint resolved";
            }

            default -> throw new BadRequestException(
                    "Invalid complaint status");
        }

        complaint.setStatus(newStatus);

        Complaint updatedComplaint =
                complaintRepository.save(complaint);

        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(updatedComplaint);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(employeeId);
        history.setReason(reason);

        complaintHistoryRepository.save(history);

        return mapToResponse(updatedComplaint);
    }

    private void validateTransition(
            ComplaintStatus current,
            ComplaintStatus next) {

        boolean valid = switch (current) {

            case PENDING_VERIFICATION ->
                    next == ComplaintStatus.ACCEPTED
                    || next == ComplaintStatus.REJECTED
                    || next == ComplaintStatus.CORRECTION_REQUIRED;

            case ACCEPTED ->
                    next == ComplaintStatus.IN_PROGRESS;

            case IN_PROGRESS ->
                    next == ComplaintStatus.RESOLVED;

            default -> false;
        };

        if (!valid) {

            throw new BadRequestException(
                    "Cannot change status from "
                    + current + " to " + next);
        }
    }

    private void validateReason(String reason) {

        if (reason == null || reason.isBlank()) {

            throw new BadRequestException(
                    "Reason is required");
        }
    }

    private ComplaintResponse mapToResponse(
            Complaint complaint) {

        ComplaintResponse response = modelMapper.map(
                complaint, ComplaintResponse.class);

        response.setUpvoteCount(
                upvoteRepository.countByComplaint_Id(
                        complaint.getId()));

        return response;
    }
}