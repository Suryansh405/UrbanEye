package com.urbaneye.user.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urbaneye.user.dto.RegionResponse;
import com.urbaneye.user.repository.RegionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final RegionRepository regionRepository;

    private final ModelMapper modelMapper;

    @Override
    public List<RegionResponse> getAllActiveRegions() {

        return regionRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(region ->
                    modelMapper.map(region, RegionResponse.class))
                .toList();
    }
}