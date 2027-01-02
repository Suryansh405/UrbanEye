package com.urbaneye.user.service;

import java.util.List;

import com.urbaneye.user.dto.EmployeeRequest;
import com.urbaneye.user.dto.EmployeeResponse;

public interface EmployeeService {

    EmployeeResponse createEmployee(
            EmployeeRequest request);

    List<EmployeeResponse> getAllEmployees();

    EmployeeResponse getEmployeeById(Long employeeId);

    void updateEmployeeStatus(
            Long employeeId, boolean active);
}