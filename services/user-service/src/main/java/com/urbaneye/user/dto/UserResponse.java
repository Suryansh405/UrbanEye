package com.urbaneye.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.Gender;
import com.urbaneye.user.enums.Role;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private LocalDate dateOfBirth;

    private Gender gender;

    private Role role;

    private AccountStatus accountStatus;

    private boolean emailVerified;

    private Long regionId;

    private String regionName;

    private boolean premium;

    private LocalDateTime createdAt;
}