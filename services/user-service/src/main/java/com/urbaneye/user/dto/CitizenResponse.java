package com.urbaneye.user.dto;

import java.time.LocalDateTime;

import com.urbaneye.user.enums.AccountStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CitizenResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private AccountStatus accountStatus;

    private boolean emailVerified;

    private Long regionId;

    private String regionName;

    private LocalDateTime createdAt;
}