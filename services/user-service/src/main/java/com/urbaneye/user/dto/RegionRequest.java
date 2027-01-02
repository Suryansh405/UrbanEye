package com.urbaneye.user.dto;

import com.urbaneye.user.enums.MunicipalCorporation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegionRequest {

    @NotBlank(message = "Region name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotNull(message = "Municipal corporation is required")
    private MunicipalCorporation municipalCorporation;
}