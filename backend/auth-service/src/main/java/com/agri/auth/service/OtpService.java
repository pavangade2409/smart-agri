package com.agri.auth.service;

import com.agri.auth.entity.OtpVerification;
import com.agri.auth.repository.OtpVerificationRepository;
import com.agri.auth.exception.OtpRateLimitException;
import com.agri.auth.exception.OtpVerificationException;
import com.agri.auth.messaging.SmsSender;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

@Service
public class OtpService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_REQUESTS_PER_HOUR = 5;

    private final OtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final SmsSender smsSender;
    private final String countryCode;

    public OtpService(
            OtpVerificationRepository otpRepository,
            PasswordEncoder passwordEncoder,
            SmsSender smsSender,
            @Value("${otp.country-code:+91}") String countryCode) {
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.smsSender = smsSender;
        this.countryCode = countryCode;
    }

    @Transactional
    public void sendOtp(String phone) {
        String otp = generateOtp();
        LocalDateTime now = LocalDateTime.now();

        otpRepository.findTopByPhoneOrderByCreatedAtDesc(phone)
                .filter(last -> last.getCreatedAt() != null
                        && last.getCreatedAt().isAfter(now.minusSeconds(60)))
                .ifPresent(last -> {
                    throw new OtpRateLimitException(
                            "Please wait before requesting another verification code"
                    );
                });

        if (otpRepository.countByPhoneAndCreatedAtAfter(
                phone,
                now.minusHours(1)
        ) >= MAX_REQUESTS_PER_HOUR) {
            throw new OtpRateLimitException(
                    "Too many verification code requests. Try again later"
            );
        }

        List<OtpVerification> previousCodes =
                otpRepository.findByPhoneAndVerifiedFalse(phone);
        previousCodes.forEach(code -> code.setVerified(true));
        otpRepository.saveAll(previousCodes);

        OtpVerification verification =
                new OtpVerification();

        verification.setPhone(phone);
        verification.setOtp(passwordEncoder.encode(otp));
        verification.setExpiresAt(now.plusMinutes(5));
        verification.setVerified(false);
        verification.setAttempts(0);
        otpRepository.save(verification);

        smsSender.send(
                countryCode + phone,
                "Your Smart Agri verification code is " + otp
                        + ". It expires in 5 minutes. Do not share this code."
        );
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            noRollbackFor = OtpVerificationException.class
    )
    public boolean verifyOtp(
            String phone,
            String otp) {
        OtpVerification verification =
                otpRepository
                        .findTopByPhoneAndVerifiedFalseOrderByCreatedAtDesc(
                                phone
                        )
                        .orElseThrow(() ->
                                new OtpVerificationException(
                                        "Verification code is invalid or expired"
                                )
                        );

        if (verification.getExpiresAt()
                .isBefore(LocalDateTime.now())) {
            verification.setVerified(true);
            otpRepository.save(verification);
            throw new OtpVerificationException(
                    "Verification code has expired"
            );
        }

        if (verification.getAttempts() >= MAX_ATTEMPTS) {
            throw new OtpVerificationException(
                    "Too many incorrect verification attempts"
            );
        }

        verification.setAttempts(
                verification.getAttempts() + 1
        );

        if (!passwordEncoder.matches(otp, verification.getOtp())) {
            otpRepository.save(verification);
            throw new OtpVerificationException(
                    "Verification code is incorrect"
            );
        }

        verification.setVerified(true);
        otpRepository.save(verification);
        return true;
    }

    private String generateOtp() {
        return String.format(
                Locale.ROOT,
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );
    }
}