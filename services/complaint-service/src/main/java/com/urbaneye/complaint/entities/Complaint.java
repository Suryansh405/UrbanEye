package com.urbaneye.complaint.entities;

import java.time.LocalDateTime;

import com.urbaneye.complaint.enums.ComplaintStatus;
import com.urbaneye.complaint.enums.Priority;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "complaints")
@Getter
@Setter
@NoArgsConstructor
public class Complaint extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(name = "region_id", nullable = false)
    private Long regionId;

    @Column(name = "employee_id")
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintStatus status = ComplaintStatus.PENDING_VERIFICATION;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.LOW;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "correction_reason", length = 500)
    private String correctionReason;

    @Column(name = "resolution_description", length = 1000)
    private String resolutionDescription;

    @Column(name = "resolution_image_url", length = 500)
    private String resolutionImageUrl;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    @Column(name = "hidden", nullable = false)
    private boolean hidden = false;

    @Column(name = "withdrawn", nullable = false)
    private boolean withdrawn = false;

    @Column(name = "previous_complaint_id")
    private Long previousComplaintId;
}