package com.urbaneye.user.service;

import java.time.LocalDateTime;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.LoginRequest;
import com.urbaneye.user.dto.LoginResponse;
import com.urbaneye.user.dto.UserResponse;
import com.urbaneye.user.entities.User;
import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.SubscriptionStatus;
import com.urbaneye.user.exception.InvalidCredentialsException;
import com.urbaneye.user.repository.SubscriptionRepository;
import com.urbaneye.user.repository.UserRepository;
import com.urbaneye.user.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final SubscriptionRepository subscriptionRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final ModelMapper modelMapper;

    @Override
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                    new InvalidCredentialsException(
                            "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        validateAccount(user);

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFirstName(),
                user.getEmail(),
                user.getRole());
    }

    @Override
    public UserResponse getCurrentUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new InvalidCredentialsException(
                            "Invalid user account"));

        validateAccount(user);

        UserResponse response =
                modelMapper.map(user, UserResponse.class);

        if (user.getRegion() != null) {

            response.setRegionId(
                    user.getRegion().getId());

            response.setRegionName(
                    user.getRegion().getName());
        }

        boolean premium =
                subscriptionRepository.hasValidSubscription(
                        userId,
                        SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        response.setPremium(premium);

        return response;
    }

    private void validateAccount(User user) {

        if (!user.isEmailVerified()
                || user.getAccountStatus()
                    == AccountStatus.PENDING_VERIFICATION) {

            throw new InvalidCredentialsException(
                    "Please verify your email first");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new InvalidCredentialsException(
                    "Account is not active");
        }
    }
}