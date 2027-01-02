package com.urbaneye.user.service;

import java.util.List;

import com.urbaneye.user.dto.DepartmentResponse;

public interface DepartmentService {

    List<DepartmentResponse> getAllActiveDepartments();

    List<DepartmentResponse> getDepartmentsByRegion(Long regionId);
}