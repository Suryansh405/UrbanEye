package com.urbaneye.complaint.entities;

import com.urbaneye.complaint.enums.ReportStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "complaint_reports",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_reporter_complaint",
            columnNames = {"reported_by", "complaint_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class ComplaintReport extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @Column(name = "reported_by", nullable = false)
    private Long reportedBy;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status = ReportStatus.PENDING;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "admin_remark", length = 500)
    private String adminRemark;
}