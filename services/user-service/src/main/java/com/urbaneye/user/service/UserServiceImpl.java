package com.urbaneye.user.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.UserRegistrationRequest;
import com.urbaneye.user.dto.UserResponse;
import com.urbaneye.user.entities.Region;
import com.urbaneye.user.entities.User;
import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.Role;
import com.urbaneye.user.exception.BadRequestException;
import com.urbaneye.user.exception.ResourceAlreadyExistsException;
import com.urbaneye.user.exception.ResourceNotFoundException;
import com.urbaneye.user.repository.RegionRepository;
import com.urbaneye.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final RegionRepository regionRepository;

    private final ModelMapper modelMapper;

    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse registerUser(
            UserRegistrationRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new ResourceAlreadyExistsException(
                    "Email already registered");
        }

        if (userRepository.existsByPhoneNumber(
                request.getPhoneNumber())) {

            throw new ResourceAlreadyExistsException(
                    "Phone number already registered");
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password exceeds the supported length");
        }

        Region region = regionRepository
                .findByIdAndActiveTrue(request.getRegionId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Region not found or inactive"));

        User user = modelMapper.map(request, User.class);

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRegion(region);

        user.setRole(Role.USER);

        user.setAccountStatus(
                AccountStatus.PENDING_VERIFICATION);

        user.setEmailVerified(false);

        User savedUser;

        try {

            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException ex) {

            throw new ResourceAlreadyExistsException(
                    "Registration conflicts with existing data");
        }

        UserResponse response =
                modelMapper.map(savedUser, UserResponse.class);

        response.setRegionId(region.getId());
        response.setRegionName(region.getName());
        response.setPremium(false);

        return response;
    }
}