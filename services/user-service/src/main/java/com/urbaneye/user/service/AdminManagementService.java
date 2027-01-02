package com.urbaneye.user.service;

import java.util.List;

import com.urbaneye.user.dto.DepartmentRequest;
import com.urbaneye.user.dto.DepartmentResponse;
import com.urbaneye.user.dto.RegionRequest;
import com.urbaneye.user.dto.RegionResponse;

public interface AdminManagementService {

    RegionResponse addRegion(RegionRequest request);

    RegionResponse updateRegion(
            Long id, RegionRequest request);

    List<RegionResponse> getAllRegions();

    void updateRegionStatus(Long id, boolean active);

    DepartmentResponse addDepartment(
            DepartmentRequest request);

    DepartmentResponse updateDepartment(
            Long id, DepartmentRequest request);

    List<DepartmentResponse> getAllDepartments();

    void updateDepartmentStatus(Long id, boolean active);
}