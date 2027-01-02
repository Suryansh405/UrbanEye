package com.urbaneye.user.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.urbaneye.user.entities.Subscription;
import com.urbaneye.user.enums.SubscriptionStatus;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUser_IdOrderByCreatedAtDesc(
            Long userId);

    @Query("""
        SELECT COUNT(s) > 0
        FROM Subscription s
        WHERE s.user.id = :userId
        AND s.status = :status
        AND s.startDate <= :currentTime
        AND s.endDate > :currentTime
        """)
    boolean hasValidSubscription(
            @Param("userId") Long userId,
            @Param("status") SubscriptionStatus status,
            @Param("currentTime") LocalDateTime currentTime);
}