package com.urbaneye.complaint.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.complaint.dto.PageResponse;
import com.urbaneye.complaint.dto.PublicComplaintResponse;
import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.FeedSort;
import com.urbaneye.complaint.exception.BadRequestException;
import com.urbaneye.complaint.repository.ComplaintRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ComplaintFeedServiceImpl
        implements ComplaintFeedService {

    private final ComplaintRepository complaintRepository;

    private final ModelMapper modelMapper;

    private static final List<ComplaintStatus> ALLOWED_STATUSES =
            List.of(
                    ComplaintStatus.ACCEPTED,
                    ComplaintStatus.IN_PROGRESS,
                    ComplaintStatus.RESOLVED);

    @Override
    public PageResponse<PublicComplaintResponse> getPublicFeed(
            Long userId,
            Long regionId,
            Long departmentId,
            ComplaintStatus status,
            FeedSort sort,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 50) {

            throw new BadRequestException(
                    "Page must be non-negative and size must be between 1 and 50");
        }

        if (status != null && !ALLOWED_STATUSES.contains(status)) {

            throw new BadRequestException(
                    "Invalid public complaint status");
        }

        if ((regionId != null && regionId <= 0)
                || (departmentId != null && departmentId <= 0)) {

            throw new BadRequestException(
                    "Invalid region or department ID");
        }

        PageRequest pageable = PageRequest.of(page, size);

        Page<Object[]> result =
                complaintRepository.findPublicFeed(
                        userId,
                        regionId,
                        departmentId,
                        status,
                        ALLOWED_STATUSES,
                        sort == FeedSort.MOST_UPVOTED,
                        pageable);

        List<PublicComplaintResponse> content =
                result.getContent()
                    .stream()
                    .map(this::mapToResponse)
                    .toList();

        return new PageResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast());
    }

    private PublicComplaintResponse mapToResponse(
            Object[] row) {

        Complaint complaint = (Complaint) row[0];

        long upvoteCount = ((Number) row[1]).longValue();

        boolean upvoted = ((Number) row[2]).intValue() == 1;

        PublicComplaintResponse response =
                modelMapper.map(
                        complaint,
                        PublicComplaintResponse.class);

        response.setUpvoteCount(upvoteCount);

        response.setUpvotedByCurrentUser(upvoted);

        return response;
    }
}