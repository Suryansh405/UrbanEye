package com.urbaneye.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.urbaneye.user.entities.Department;
import com.urbaneye.user.entities.EmployeeAssignment;
import com.urbaneye.user.enums.AccountStatus;

public interface EmployeeAssignmentRepository
        extends JpaRepository<EmployeeAssignment, Long> {

    Optional<EmployeeAssignment> findByEmployee_Id(
            Long employeeId);

    Optional<EmployeeAssignment> findByDepartment_IdAndRegion_Id(
            Long departmentId,
            Long regionId);

    boolean existsByDepartment_IdAndRegion_Id(
            Long departmentId,
            Long regionId);

    boolean existsByEmployee_Id(Long employeeId);

    @Query("""
        SELECT ea.department
        FROM EmployeeAssignment ea
        WHERE ea.region.id = :regionId
        AND ea.region.active = true
        AND ea.department.active = true
        AND ea.employee.accountStatus = :status
        ORDER BY ea.department.name
        """)
    List<Department> findAvailableDepartments(
            @Param("regionId") Long regionId,
            @Param("status") AccountStatus status);
}