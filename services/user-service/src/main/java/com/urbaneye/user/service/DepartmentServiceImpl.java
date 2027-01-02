package com.urbaneye.user.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.DepartmentResponse;
import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.exception.ResourceNotFoundException;
import com.urbaneye.user.repository.DepartmentRepository;
import com.urbaneye.user.repository.EmployeeAssignmentRepository;
import com.urbaneye.user.repository.RegionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    private final EmployeeAssignmentRepository
            employeeAssignmentRepository;

    private final RegionRepository regionRepository;

    private final ModelMapper modelMapper;

    @Override
    public List<DepartmentResponse> getAllActiveDepartments() {

        return departmentRepository
                .findByActiveTrueOrderByNameAsc()
                .stream()
                .map(department ->
                    modelMapper.map(
                        department, DepartmentResponse.class))
                .toList();
    }

    @Override
    public List<DepartmentResponse> getDepartmentsByRegion(
            Long regionId) {

        regionRepository.findByIdAndActiveTrue(regionId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Region not found or inactive"));

        return employeeAssignmentRepository
                .findAvailableDepartments(
                        regionId, AccountStatus.ACTIVE)
                .stream()
                .map(department ->
                    modelMapper.map(
                        department, DepartmentResponse.class))
                .toList();
    }
}