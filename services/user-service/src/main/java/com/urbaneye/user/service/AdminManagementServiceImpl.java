package com.urbaneye.user.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.DepartmentRequest;
import com.urbaneye.user.dto.DepartmentResponse;
import com.urbaneye.user.dto.RegionRequest;
import com.urbaneye.user.dto.RegionResponse;
import com.urbaneye.user.entities.Department;
import com.urbaneye.user.entities.Region;
import com.urbaneye.user.exception.ResourceAlreadyExistsException;
import com.urbaneye.user.exception.ResourceNotFoundException;
import com.urbaneye.user.repository.DepartmentRepository;
import com.urbaneye.user.repository.RegionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AdminManagementServiceImpl
        implements AdminManagementService {

    private final RegionRepository regionRepository;

    private final DepartmentRepository departmentRepository;

    private final ModelMapper modelMapper;

    @Override
    public RegionResponse addRegion(RegionRequest request) {

        String name = request.getName().trim();

        if (regionRepository.existsByNameIgnoreCase(name)) {

            throw new ResourceAlreadyExistsException(
                    "Region already exists");
        }

        Region region = modelMapper.map(
                request, Region.class);

        region.setName(name);
        region.setActive(true);

        Region savedRegion = regionRepository.save(region);

        return modelMapper.map(
                savedRegion, RegionResponse.class);
    }

    @Override
    public RegionResponse updateRegion(
            Long id, RegionRequest request) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Region not found"));

        String name = request.getName().trim();

        if (regionRepository
                .existsByNameIgnoreCaseAndIdNot(name, id)) {

            throw new ResourceAlreadyExistsException(
                    "Region already exists");
        }

        region.setName(name);

        region.setMunicipalCorporation(
                request.getMunicipalCorporation());

        Region updatedRegion = regionRepository.save(region);

        return modelMapper.map(
                updatedRegion, RegionResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegionResponse> getAllRegions() {

        return regionRepository.findAll()
                .stream()
                .map(region ->
                    modelMapper.map(
                            region, RegionResponse.class))
                .toList();
    }

    @Override
    public void updateRegionStatus(Long id, boolean active) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Region not found"));

        region.setActive(active);
    }

    @Override
    public DepartmentResponse addDepartment(
            DepartmentRequest request) {

        String name = request.getName().trim();

        if (departmentRepository.existsByNameIgnoreCase(name)) {

            throw new ResourceAlreadyExistsException(
                    "Department already exists");
        }

        Department department = modelMapper.map(
                request, Department.class);

        department.setName(name);
        department.setActive(true);

        Department savedDepartment =
                departmentRepository.save(department);

        return modelMapper.map(
                savedDepartment, DepartmentResponse.class);
    }

    @Override
    public DepartmentResponse updateDepartment(
            Long id, DepartmentRequest request) {

        Department department = departmentRepository
                .findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Department not found"));

        String name = request.getName().trim();

        if (departmentRepository
                .existsByNameIgnoreCaseAndIdNot(name, id)) {

            throw new ResourceAlreadyExistsException(
                    "Department already exists");
        }

        department.setName(name);
        department.setDescription(request.getDescription());

        Department updatedDepartment =
                departmentRepository.save(department);

        return modelMapper.map(
                updatedDepartment, DepartmentResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(department ->
                    modelMapper.map(
                            department, DepartmentResponse.class))
                .toList();
    }

    @Override
    public void updateDepartmentStatus(
            Long id, boolean active) {

        Department department = departmentRepository
                .findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Department not found"));

        department.setActive(active);
    }
}