package com.resorthub.controller;

import com.resorthub.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping({"/api/otp", "/api/auth"})
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    /**
     * POST /api/otp/send-otp OR /api/auth/send-otp
     * Body: { "mobile": "9876543210" } OR { "phone": "9876543210" }
     */
    @PostMapping({"/send-otp", "/send"})
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        if (mobile == null || mobile.isBlank()) {
            mobile = request.get("phone");
        }
        if (mobile == null || mobile.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required."));
        }
        otpService.sendOtp(mobile);
        return ResponseEntity.ok(Map.of("success", true, "message", "OTP generated successfully"));
    }

    /**
     * POST /api/otp/verify-otp OR /api/auth/verify-otp
     * Body: { "mobile": "9876543210", "otp": "1234" }
     */
    @PostMapping({"/verify-otp", "/verify"})
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        if (mobile == null || mobile.isBlank()) {
            mobile = request.get("phone");
        }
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
