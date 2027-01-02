package com.urbaneye.complaint.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "upvotes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_user_complaint_upvote",
            columnNames = {"user_id", "complaint_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Upvote extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;
}