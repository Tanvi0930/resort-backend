package com.resorthub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ⚠️  DEVELOPMENT-ONLY OTP IMPLEMENTATION — DO NOT USE IN PRODUCTION ⚠️
 *
 * OTPs are stored in memory and printed to the console/logs.
 * There is NO SMS delivery. This class must be replaced with a real
 * SMS provider implementation (Firebase, MSG91, Twilio, AWS SNS, etc.)
 * before going to production. Simply implement OtpService and swap this bean.
 */
@Service
public class DevOtpService implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(DevOtpService.class);
    private static final long OTP_VALIDITY_SECONDS = 300; // 5 minutes

    // Stores mobile -> OtpEntry (otp + expiry)
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    // Tracks verified mobile numbers
    private final Set<String> verifiedMobiles = ConcurrentHashMap.newKeySet();

    @Override
    public void sendOtp(String mobile) {
        String otp = String.format("%06d", new Random().nextInt(1_000_000));
        Instant expiry = Instant.now().plusSeconds(OTP_VALIDITY_SECONDS);
        otpStore.put(mobile, new OtpEntry(otp, expiry));

        // ⚠️ DEV ONLY — OTP is logged to console instead of being sent via SMS
        log.info("[DEV-OTP] Mobile: {} | OTP: {} | Expires at: {}", mobile, otp, expiry);
    }

    @Override
    public void verifyOtp(String mobile, String otp) {
        OtpEntry entry = otpStore.get(mobile);

        if (entry == null) {
            throw new IllegalArgumentException("OTP not found. Please request a new OTP.");
        }
        if (Instant.now().isAfter(entry.expiry())) {
            otpStore.remove(mobile);
            throw new IllegalArgumentException("OTP has expired. Please request a new OTP.");
        }
        if (!entry.otp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP. Please try again.");
        }

        otpStore.remove(mobile);
        verifiedMobiles.add(mobile);
        log.info("[DEV-OTP] Mobile {} successfully verified.", mobile);
    }

    public boolean isVerified(String mobile) {
        return verifiedMobiles.contains(mobile);
    }

    private record OtpEntry(String otp, Instant expiry) {}
}
