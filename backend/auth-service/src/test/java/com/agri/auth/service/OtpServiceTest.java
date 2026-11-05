package com.agri.auth.service;

import com.agri.auth.entity.OtpVerification;
import com.agri.auth.exception.OtpVerificationException;
import com.agri.auth.messaging.SmsSender;
import com.agri.auth.repository.OtpVerificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    @Mock
    private OtpVerificationRepository otpRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SmsSender smsSender;

    private OtpService otpService;

    @BeforeEach
    void setUp() {
        otpService = new OtpService(
                otpRepository,
                passwordEncoder,
                smsSender,
                "+91"
        );
    }

    @Test
    void sendsSixDigitCodeAndStoresOnlyItsHash() {
        when(otpRepository.findTopByPhoneOrderByCreatedAtDesc("9876543210"))
                .thenReturn(Optional.empty());
        when(otpRepository.countByPhoneAndCreatedAtAfter(
                eq("9876543210"),
                any(LocalDateTime.class)
        )).thenReturn(0L);
        when(otpRepository.findByPhoneAndVerifiedFalse("9876543210"))
                .thenReturn(List.of());
        when(passwordEncoder.encode(anyString()))
                .thenAnswer(invocation -> "hashed-" + invocation.getArgument(0));

        otpService.sendOtp("9876543210");

        ArgumentCaptor<OtpVerification> verificationCaptor =
                ArgumentCaptor.forClass(OtpVerification.class);
        verify(otpRepository).save(verificationCaptor.capture());
        OtpVerification savedVerification = verificationCaptor.getValue();
        assertTrue(savedVerification.getOtp().startsWith("hashed-"));
        assertFalse(savedVerification.isVerified());
        assertEquals(0, savedVerification.getAttempts());
        assertTrue(savedVerification.getExpiresAt().isAfter(LocalDateTime.now()));

        ArgumentCaptor<String> messageCaptor =
                ArgumentCaptor.forClass(String.class);
        verify(smsSender).send(eq("+919876543210"), messageCaptor.capture());
        Matcher codeMatcher = Pattern.compile("\\b\\d{6}\\b")
                .matcher(messageCaptor.getValue());
        assertTrue(codeMatcher.find());
        assertEquals("hashed-" + codeMatcher.group(), savedVerification.getOtp());
    }

    @Test
    void persistsFailedAttemptAndRejectsIncorrectCode() {
        OtpVerification verification = new OtpVerification();
        verification.setOtp("hashed-code");
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        when(otpRepository
                .findTopByPhoneAndVerifiedFalseOrderByCreatedAtDesc("9876543210"))
                .thenReturn(Optional.of(verification));
        when(passwordEncoder.matches("123456", "hashed-code"))
                .thenReturn(false);

        assertThrows(
                OtpVerificationException.class,
                () -> otpService.verifyOtp("9876543210", "123456")
        );

        assertEquals(1, verification.getAttempts());
        assertFalse(verification.isVerified());
        verify(otpRepository).save(verification);
    }

    @Test
    void consumesCodeAfterSuccessfulVerification() {
        OtpVerification verification = new OtpVerification();
        verification.setOtp("hashed-code");
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        when(otpRepository
                .findTopByPhoneAndVerifiedFalseOrderByCreatedAtDesc("9876543210"))
                .thenReturn(Optional.of(verification));
        when(passwordEncoder.matches("123456", "hashed-code"))
                .thenReturn(true);

        assertTrue(otpService.verifyOtp("9876543210", "123456"));

        assertTrue(verification.isVerified());
        assertEquals(1, verification.getAttempts());
        verify(otpRepository).save(verification);
    }

    @Test
    void rejectsCodesAfterFiveFailedAttempts() {
        OtpVerification verification = new OtpVerification();
        verification.setOtp("hashed-code");
        verification.setAttempts(5);
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        when(otpRepository
                .findTopByPhoneAndVerifiedFalseOrderByCreatedAtDesc("9876543210"))
                .thenReturn(Optional.of(verification));

        assertThrows(
                OtpVerificationException.class,
                () -> otpService.verifyOtp("9876543210", "123456")
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(otpRepository, never()).save(verification);
    }
}
