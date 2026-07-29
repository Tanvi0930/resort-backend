package com.resorthub.service;

/**
 * OTP service contract.
 * To switch to a real SMS provider (Firebase, MSG91, Twilio, AWS SNS),
 * create a new implementation of this interface and replace DevOtpService
 * as the active Spring bean — no changes needed in the controller or API contract.
 */
public interface OtpService {

    /** Generate and dispatch an OTP for the given mobile number. */
    void sendOtp(String mobile);

    /**
     * Verify the OTP for the given mobile number.
     * On success, marks the number as verified and removes the stored OTP.
     * Throws IllegalArgumentException for invalid/expired OTP.
     */
    void verifyOtp(String mobile, String otp);
}
