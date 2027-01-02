package com.urbaneye.user.service;

import com.urbaneye.user.dto.CitizenResponse;
import com.urbaneye.user.dto.PageResponse;

public interface CitizenManagementService {

    PageResponse<CitizenResponse> getCitizens(
            int page, int size);

    CitizenResponse getCitizenById(Long userId);

    CitizenResponse suspendCitizen(Long userId);

    CitizenResponse reactivateCitizen(Long userId);
}