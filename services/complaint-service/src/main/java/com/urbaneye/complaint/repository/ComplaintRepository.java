package com.urbaneye.complaint.repository;



import java.time.LocalDateTime;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.complaint.entities.Complaint;
import com.urbaneye.complaint.enums.ComplaintStatus;
import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;









public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    List<Complaint> findByUserIdOrderByCreatedAtDesc(
            Long userId);

    List<Complaint> findByEmployeeIdAndWithdrawnFalse(
            Long employeeId);

    List<Complaint> findByEmployeeIdAndStatusAndWithdrawnFalse(
            Long employeeId,
            ComplaintStatus status);

    long countByUserIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            Long userId,
            LocalDateTime start,
            LocalDateTime end);
    
    List<Complaint> findByUserIdAndWithdrawnFalseOrderByCreatedAtDesc(
            Long userId);

    Optional<Complaint> findByIdAndUserIdAndWithdrawnFalse(
            Long id,
            Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Complaint c
        WHERE c.id = :complaintId
        AND c.userId = :userId
        AND c.withdrawn = false
        """)
    Optional<Complaint> findOwnedComplaintForUpdate(
            @Param("complaintId") Long complaintId,
            @Param("userId") Long userId);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Complaint c
        WHERE c.id = :complaintId
        AND c.employeeId = :employeeId
        AND c.withdrawn = false
        AND c.hidden = false
        """)
    Optional<Complaint> findAssignedComplaintForUpdate(
            @Param("complaintId") Long complaintId,
            @Param("employeeId") Long employeeId);
    List<Complaint>
    findByEmployeeIdAndWithdrawnFalseAndHiddenFalseOrderByCreatedAtDesc(
            Long employeeId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Complaint c
        WHERE c.id = :complaintId
        AND c.hidden = false
        AND c.withdrawn = false
        """)
    Optional<Complaint> findVisibleComplaintForUpdate(
            @Param("complaintId") Long complaintId);
    @Query(
    	    value = """
    	        SELECT c,
    	               COUNT(u.id),
    	               MAX(CASE WHEN u.userId = :userId
    	                        THEN 1 ELSE 0 END)
    	        FROM Complaint c
    	        LEFT JOIN Upvote u ON u.complaint = c
    	        WHERE c.hidden = false
    	        AND c.withdrawn = false
    	        AND c.status IN :allowedStatuses
    	        AND (:regionId IS NULL
    	             OR c.regionId = :regionId)
    	        AND (:departmentId IS NULL
    	             OR c.departmentId = :departmentId)
    	        AND (:status IS NULL
    	             OR c.status = :status)
    	        GROUP BY c
    	        ORDER BY
    	            CASE WHEN :mostUpvoted = true
    	                 THEN COUNT(u.id)
    	                 ELSE 0 END DESC,
    	            c.createdAt DESC,
    	            c.id DESC
    	        """,

    	    countQuery = """
    	        SELECT COUNT(c)
    	        FROM Complaint c
    	        WHERE c.hidden = false
    	        AND c.withdrawn = false
    	        AND c.status IN :allowedStatuses
    	        AND (:regionId IS NULL
    	             OR c.regionId = :regionId)
    	        AND (:departmentId IS NULL
    	             OR c.departmentId = :departmentId)
    	        AND (:status IS NULL
    	             OR c.status = :status)
    	        """
    	)
    	Page<Object[]> findPublicFeed(
    	        @Param("userId") Long userId,
    	        @Param("regionId") Long regionId,
    	        @Param("departmentId") Long departmentId,
    	        @Param("status") ComplaintStatus status,
    	        @Param("allowedStatuses")
    	        List<ComplaintStatus> allowedStatuses,
    	        @Param("mostUpvoted") boolean mostUpvoted,
    	        Pageable pageable);
    	
    	@Lock(LockModeType.PESSIMISTIC_WRITE)
    	@Query("""
    	        SELECT c FROM Complaint c
    	        WHERE c.id = :complaintId
    	        AND c.hidden = false
    	        AND c.withdrawn = false
    	        """)
    	Optional<Complaint> findReportableComplaintForUpdate(
    	        @Param("complaintId") Long complaintId);
    
    
}