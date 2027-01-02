package com.urbaneye.user.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.EmployeeRequest;
import com.urbaneye.user.dto.EmployeeResponse;
import com.urbaneye.user.entities.Department;
import com.urbaneye.user.entities.EmployeeAssignment;
import com.urbaneye.user.entities.Region;
import com.urbaneye.user.entities.User;
import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.Role;
import com.urbaneye.user.exception.BadRequestException;
import com.urbaneye.user.exception.ResourceAlreadyExistsException;
import com.urbaneye.user.exception.ResourceNotFoundException;
import com.urbaneye.user.repository.DepartmentRepository;
import com.urbaneye.user.repository.EmployeeAssignmentRepository;
import com.urbaneye.user.repository.RegionRepository;
import com.urbaneye.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final UserRepository userRepository;

    private final RegionRepository regionRepository;

    private final DepartmentRepository departmentRepository;

    private final EmployeeAssignmentRepository
            employeeAssignmentRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public EmployeeResponse createEmployee(
            EmployeeRequest request) {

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
                    "Password exceeds supported length");
        }

        Region region = regionRepository
                .findByIdAndActiveTrue(request.getRegionId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Region not found or inactive"));

        Department department = departmentRepository
                .findByIdAndActiveTrue(request.getDepartmentId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Department not found or inactive"));

        if (employeeAssignmentRepository
                .existsByDepartment_IdAndRegion_Id(
                        department.getId(),
                        region.getId())) {

            throw new ResourceAlreadyExistsException(
                    "Employee already assigned to this department and region");
        }

        User employee = new User();

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setPhoneNumber(request.getPhoneNumber());

        employee.setPassword(
                passwordEncoder.encode(request.getPassword()));

        employee.setRole(Role.DEPARTMENT_EMPLOYEE);

        employee.setAccountStatus(
                AccountStatus.PENDING_VERIFICATION);

        employee.setEmailVerified(false);
        employee.setRegion(region);

        try {

            User savedEmployee =
                    userRepository.saveAndFlush(employee);

            EmployeeAssignment assignment =
                    new EmployeeAssignment();

            assignment.setEmployee(savedEmployee);
            assignment.setDepartment(department);
            assignment.setRegion(region);

            employeeAssignmentRepository.saveAndFlush(
                    assignment);

            return mapToResponse(assignment);

        } catch (DataIntegrityViolationException ex) {

            throw new ResourceAlreadyExistsException(
                    "Employee details or assignment already exist");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {

        return employeeAssignmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(
            Long employeeId) {

        EmployeeAssignment assignment =
                employeeAssignmentRepository
                    .findByEmployee_Id(employeeId)
                    .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        return mapToResponse(assignment);
    }

    @Override
    public void updateEmployeeStatus(
            Long employeeId, boolean active) {

        EmployeeAssignment assignment =
                employeeAssignmentRepository
                    .findByEmployee_Id(employeeId)
                    .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        User employee = assignment.getEmployee();

        if (active && !employee.isEmailVerified()) {

            throw new BadRequestException(
                    "Employee email verification is required");
        }

        employee.setAccountStatus(
                active
                    ? AccountStatus.ACTIVE
                    : AccountStatus.DEACTIVATED);
    }

    private EmployeeResponse mapToResponse(
            EmployeeAssignment assignment) {

        User employee = assignment.getEmployee();

        EmployeeResponse response = new EmployeeResponse();

        response.setEmployeeId(employee.getId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setPhoneNumber(employee.getPhoneNumber());
        response.setAccountStatus(employee.getAccountStatus());

        response.setDepartmentId(
                assignment.getDepartment().getId());

        response.setDepartmentName(
                assignment.getDepartment().getName());

        response.setRegionId(
                assignment.getRegion().getId());

        response.setRegionName(
                assignment.getRegion().getName());

        return response;
    }
}