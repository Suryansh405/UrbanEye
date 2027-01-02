package com.urbaneye.user.dto;

import com.urbaneye.user.enums.MunicipalCorporation;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegionResponse {

    private Long id;

    private String name;

    private MunicipalCorporation municipalCorporation;

    private boolean active;
}