package com.agri.auth.repository;

import com.agri.auth.entity.OtpVerification;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OtpVerificationRepository
        extends JpaRepository<OtpVerification, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OtpVerification>
    findTopByPhoneAndVerifiedFalseOrderByCreatedAtDesc(
            String phone
    );

    Optional<OtpVerification> findTopByPhoneOrderByCreatedAtDesc(
            String phone
    );

    List<OtpVerification> findByPhoneAndVerifiedFalse(String phone);

    long countByPhoneAndCreatedAtAfter(
            String phone,
            LocalDateTime createdAt
    );
}
