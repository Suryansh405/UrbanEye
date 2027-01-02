package com.urbaneye.user.dto;

import com.urbaneye.user.enums.AccountStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeResponse {

    private Long employeeId;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private Long departmentId;

    private String departmentName;

    private Long regionId;

    private String regionName;

    private AccountStatus accountStatus;
}