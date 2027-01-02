package com.urbaneye.complaint.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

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

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;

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
}