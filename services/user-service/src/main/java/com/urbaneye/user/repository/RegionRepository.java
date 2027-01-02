package com.urbaneye.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.user.entities.Region;
import com.urbaneye.user.enums.MunicipalCorporation;

public interface RegionRepository
        extends JpaRepository<Region, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Region> findByActiveTrueOrderByNameAsc();

    Optional<Region> findByIdAndActiveTrue(Long id);

    List<Region> findByMunicipalCorporationAndActiveTrue(
            MunicipalCorporation municipalCorporation);
    
    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id);
}