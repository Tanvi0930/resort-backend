package com.resorthub.controller;

import com.resorthub.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    /**
     * POST /api/auth/send-otp
     * Body: { "mobile": "9876543210" }
     * Generates a 6-digit OTP, logs it to console (DEV only), and returns success.
     */
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        if (mobile == null || mobile.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required."));
        }
        otpService.sendOtp(mobile);
        return ResponseEntity.ok(Map.of("success", true, "message", "OTP generated successfully"));
    }

    /**
     * POST /api/auth/verify-otp
     * Body: { "mobile": "9876543210", "otp": "123456" }
     * Validates OTP existence, expiry, and correctness.
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        String otp = request.get("otp");

        if (mobile == null || mobile.isBlank() || otp == null || otp.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number and OTP are required."));
        }

        try {
            otpService.verifyOtp(mobile, otp);
            return ResponseEntity.ok(Map.of("success", true, "message", "Mobile number verified successfully."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
