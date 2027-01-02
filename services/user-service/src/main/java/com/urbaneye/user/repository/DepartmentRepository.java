package com.urbaneye.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.user.entities.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Department> findByActiveTrueOrderByNameAsc();

    Optional<Department> findByIdAndActiveTrue(Long id);
    
    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id);
}