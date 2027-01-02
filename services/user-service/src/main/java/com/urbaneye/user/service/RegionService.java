package com.urbaneye.user.service;

import java.util.List;

import com.urbaneye.user.dto.RegionResponse;

public interface RegionService {

    List<RegionResponse> getAllActiveRegions();
}