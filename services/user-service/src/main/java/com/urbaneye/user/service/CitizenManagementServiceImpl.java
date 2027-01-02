package com.urbaneye.user.service;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.CitizenResponse;
import com.urbaneye.user.dto.PageResponse;
import com.urbaneye.user.entities.User;
import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.Role;
import com.urbaneye.user.exception.BadRequestException;
import com.urbaneye.user.exception.ResourceNotFoundException;
import com.urbaneye.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CitizenManagementServiceImpl
        implements CitizenManagementService {

    private final UserRepository userRepository;

    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CitizenResponse> getCitizens(
            int page, int size) {

        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException(
                    "Invalid pagination parameters");
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        Page<User> citizens = userRepository
                .findByRole(Role.USER, pageable);

        return new PageResponse<>(
                citizens.getContent()
                        .stream()
                        .map(this::mapToResponse)
                        .toList(),
                citizens.getNumber(),
                citizens.getSize(),
                citizens.getTotalElements(),
                citizens.getTotalPages(),
                citizens.isLast());
    }

    @Override
    @Transactional(readOnly = true)
    public CitizenResponse getCitizenById(Long userId) {

        return mapToResponse(findCitizen(userId));
    }

    @Override
    public CitizenResponse suspendCitizen(Long userId) {

        User user = findCitizen(userId);

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new BadRequestException(
                    "Only active citizens can be suspended");
        }

        user.setAccountStatus(AccountStatus.SUSPENDED);

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public CitizenResponse reactivateCitizen(Long userId) {

        User user = findCitizen(userId);

        if (user.getAccountStatus() != AccountStatus.SUSPENDED) {

            throw new BadRequestException(
                    "Only suspended citizens can be reactivated");
        }

        if (!user.isEmailVerified()) {

            throw new BadRequestException(
                    "Citizen email is not verified");
        }

        user.setAccountStatus(AccountStatus.ACTIVE);

        return mapToResponse(userRepository.save(user));
    }

    private User findCitizen(Long userId) {

        return userRepository
                .findByIdAndRole(userId, Role.USER)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Citizen not found"));
    }

    private CitizenResponse mapToResponse(User user) {

        CitizenResponse response =
                modelMapper.map(user, CitizenResponse.class);

        if (user.getRegion() != null) {

            response.setRegionId(
                    user.getRegion().getId());

            response.setRegionName(
                    user.getRegion().getName());
        }

        return response;
    }
}