package com.urbaneye.complaint.service;

import java.time.LocalDate;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.urbaneye.complaint.dto.ComplaintRequest;
import com.urbaneye.complaint.dto.ComplaintResponse;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.entities.ComplaintHistory;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.Priority;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.repository.ComplaintHistoryRepository;
import com.urbaneye.complaint.repository.ComplaintRepository;
import com.urbaneye.complaint.repository.UpvoteRepository;

import lombok.RequiredArgsConstructor;
import com.urbaneye.complaint.dto.ComplaintUpdateRequest;
import com.urbaneye.complaint.exception.ResourceNotFoundException;
@Service
@Transactional
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UpvoteRepository upvoteRepository;
    private final ComplaintHistoryRepository
            complaintHistoryRepository;

    private final ImageStorageService imageStorageService;

    private final ModelMapper modelMapper;

    @Override
    public ComplaintResponse registerComplaint(
            ComplaintRequest request,
            Long userId,
            Long employeeId,
            int dailyLimit) {

        LocalDate today = LocalDate.now(
                ZoneId.of("Asia/Kolkata"));

        LocalDateTime start = today.atStartOfDay();

        LocalDateTime end = today.plusDays(1).atStartOfDay();

        long count = complaintRepository
                .countByUserIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                        userId, start, end);

        if (count >= dailyLimit) {
            throw new BadRequestException(
                    "Daily complaint limit reached");
        }

        if (request.getPreviousComplaintId() != null) {

            Complaint previous = complaintRepository
                    .findById(request.getPreviousComplaintId())
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Previous complaint not found"));

            if (!previous.getUserId().equals(userId)
                    || previous.getStatus()
                        != ComplaintStatus.RESOLVED) {

                throw new BadRequestException(
                        "Invalid previous complaint reference");
            }
        }

        Complaint complaint =
                modelMapper.map(request, Complaint.class);

        String filename =
                imageStorageService.saveImage(request.getImage());

        TransactionSynchronizationManager
                .registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCompletion(int status) {

                            if (status == STATUS_ROLLED_BACK) {
                                imageStorageService
                                        .deleteImage(filename);
                            }
                        }
                    });

        complaint.setUserId(userId);
        complaint.setEmployeeId(employeeId);
        complaint.setImageUrl(filename);
        complaint.setStatus(
                ComplaintStatus.PENDING_VERIFICATION);
        complaint.setPriority(Priority.LOW);
        complaint.setHidden(false);
        complaint.setWithdrawn(false);

        Complaint savedComplaint =
                complaintRepository.save(complaint);

        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(savedComplaint);
        history.setPreviousStatus(null);
        history.setNewStatus(
                ComplaintStatus.PENDING_VERIFICATION);
        history.setChangedBy(userId);
        history.setReason("Complaint registered");

        complaintHistoryRepository.save(history);

        return modelMapper.map(
                savedComplaint, ComplaintResponse.class);
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(Long userId) {

        return complaintRepository
                .findByUserIdAndWithdrawnFalseOrderByCreatedAtDesc(
                        userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(
            Long complaintId,
            Long userId) {

        Complaint complaint = complaintRepository
                .findByIdAndUserIdAndWithdrawnFalse(
                        complaintId, userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));

        return mapToResponse(complaint);
    }
    @Override
    public ComplaintResponse updateComplaint(
            Long complaintId,
            Long userId,
            Long employeeId,
            ComplaintUpdateRequest request) {

        Complaint complaint = complaintRepository
                .findOwnedComplaintForUpdate(
                        complaintId, userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));

        ComplaintStatus previousStatus = complaint.getStatus();

        if (previousStatus != ComplaintStatus.PENDING_VERIFICATION
                && previousStatus
                    != ComplaintStatus.CORRECTION_REQUIRED) {

            throw new BadRequestException(
                    "Verified complaints cannot be edited");
        }

        if (complaint.isHidden()) {
            throw new BadRequestException(
                    "Hidden complaints cannot be edited");
        }

        complaint.setTitle(request.getTitle().trim());
        complaint.setDescription(request.getDescription().trim());
        complaint.setAddress(request.getAddress().trim());
        complaint.setRegionId(request.getRegionId());
        complaint.setDepartmentId(request.getDepartmentId());
        complaint.setEmployeeId(employeeId);

        if (request.getImage() != null
                && !request.getImage().isEmpty()) {

            String oldImage = complaint.getImageUrl();

            String newImage =
                    imageStorageService.saveImage(request.getImage());

            TransactionSynchronizationManager
                    .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {
                                imageStorageService
                                        .deleteImage(oldImage);
                            }

                            @Override
                            public void afterCompletion(int status) {

                                if (status == STATUS_ROLLED_BACK) {
                                    imageStorageService
                                            .deleteImage(newImage);
                                }
                            }
                        });

            complaint.setImageUrl(newImage);
        }

        complaint.setStatus(
                ComplaintStatus.PENDING_VERIFICATION);

        complaint.setCorrectionReason(null);

        Complaint updatedComplaint =
                complaintRepository.save(complaint);

        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(updatedComplaint);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(
                ComplaintStatus.PENDING_VERIFICATION);
        history.setChangedBy(userId);

        history.setReason(
                previousStatus == ComplaintStatus.CORRECTION_REQUIRED
                    ? "Complaint corrected and resubmitted"
                    : "Complaint updated by citizen");

        complaintHistoryRepository.save(history);

        return mapToResponse(updatedComplaint);
    }
    
    @Override
    public void withdrawComplaint(
            Long complaintId,
            Long userId) {

        Complaint complaint = complaintRepository
                .findOwnedComplaintForUpdate(
                        complaintId, userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Complaint not found"));

        if (complaint.getStatus()
                != ComplaintStatus.PENDING_VERIFICATION
                && complaint.getStatus()
                != ComplaintStatus.CORRECTION_REQUIRED) {

            throw new BadRequestException(
                    "Verified complaints cannot be withdrawn");
        }

        complaint.setWithdrawn(true);

        complaintRepository.save(complaint);

        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(complaint);
        history.setPreviousStatus(complaint.getStatus());
        history.setNewStatus(complaint.getStatus());
        history.setChangedBy(userId);
        history.setReason("Complaint withdrawn by citizen");

        complaintHistoryRepository.save(history);
    }
    
    private ComplaintResponse mapToResponse(
            Complaint complaint) {

        ComplaintResponse response =
                modelMapper.map(
                        complaint, ComplaintResponse.class);

        response.setUpvoteCount(
                upvoteRepository.countByComplaint_Id(
                        complaint.getId()));

        return response;
    }
    
    
    
}