package com.resorthub.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resorthub.model.Booking;
import com.resorthub.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Value("${razorPay.key:}")
    private String razorPayKey;

    @Value("${razorPay.secret:}")
    private String razorPaySecret;

    @Autowired
    private BookingRepository bookingRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private String cleanKey() {
        return razorPayKey == null ? "" : razorPayKey.trim();
    }

    private String cleanSecret() {
        return razorPaySecret == null ? "" : razorPaySecret.trim();
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getPaymentConfig() {
        String key = cleanKey();
        String secret = cleanSecret();
        boolean configured = !key.isEmpty() && !secret.isEmpty();

        Map<String, Object> body = new HashMap<>();
        body.put("keyId", key);
        body.put("configured", configured);
        body.put("testMode", key.startsWith("rzp_test_"));
        return ResponseEntity.ok(body);
    }

    @PostMapping("/create-order")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> payload) {
        String key = cleanKey();
        String secret = cleanSecret();

        if (key.isEmpty() || secret.isEmpty()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Razorpay keys are not configured in application.properties"));
        }

        try {
            Object rawAmount = payload.get("amount");
            double amountInr = rawAmount instanceof Number
                    ? ((Number) rawAmount).doubleValue()
                    : Double.parseDouble(String.valueOf(rawAmount));

            long amountPaise = Math.round(amountInr * 100.0);
            if (amountPaise < 100) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Payment amount must be at least ₹1.00"));
            }

            String currency = payload.get("currency") != null
                    ? String.valueOf(payload.get("currency")).trim().toUpperCase()
                    : "INR";
            String receipt = payload.get("receipt") != null
                    ? String.valueOf(payload.get("receipt")).trim()
                    : "RH-" + System.currentTimeMillis();
            if (receipt.length() > 40) {
                receipt = receipt.substring(0, 40);
            }

            Map<String, Object> orderRequest = new HashMap<>();
            orderRequest.put("amount", amountPaise);
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", receipt);
            orderRequest.put("payment_capture", 1);

            String requestJson = objectMapper.writeValueAsString(orderRequest);
            String basicAuth = Base64.getEncoder()
                    .encodeToString((key + ":" + secret).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + basicAuth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                Map<String, Object> errorBody = new HashMap<>();
                errorBody.put("error", "Failed to create Razorpay order");
                errorBody.put("status", response.statusCode());
                errorBody.put("details", response.body());
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(errorBody);
            }

            Map<String, Object> orderResponse = objectMapper.readValue(
                    response.body(), new TypeReference<Map<String, Object>>() {});

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderResponse.get("id"));
            result.put("amount", orderResponse.get("amount"));
            result.put("currency", orderResponse.get("currency"));
            result.put("keyId", key);
            result.put("testMode", key.startsWith("rzp_test_"));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not create Razorpay order: " + e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestBody Map<String, Object> payload) {
        String secret = cleanSecret();
        if (secret.isEmpty()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("verified", false, "error", "Razorpay secret is not configured"));
        }

        try {
            String orderId = payload.get("razorpayOrderId") == null ? "" : String.valueOf(payload.get("razorpayOrderId")).trim();
            String paymentId = payload.get("razorpayPaymentId") == null ? "" : String.valueOf(payload.get("razorpayPaymentId")).trim();
            String signature = payload.get("razorpaySignature") == null ? "" : String.valueOf(payload.get("razorpaySignature")).trim();

            if (orderId.isEmpty() || paymentId.isEmpty() || signature.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "verified", false,
                        "error", "Missing Razorpay payment verification fields"
                ));
            }

            String expectedSignature = hmacSha256Hex(orderId + "|" + paymentId, secret);
            boolean isValid = MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signature.toLowerCase().getBytes(StandardCharsets.UTF_8)
            );

            if (!isValid) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "verified", false,
                        "error", "Invalid Razorpay signature"
                ));
            }

            // Save confirmed booking only after signature verification succeeds
            Booking savedBooking = null;
            Object bookingObj = payload.get("booking");
            if (bookingObj instanceof Map<?, ?>) {
                Booking booking = objectMapper.convertValue(bookingObj, Booking.class);
                booking.setStatus("Confirmed");
                savedBooking = bookingRepository.save(booking);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("verified", true);
            result.put("orderId", orderId);
            result.put("paymentId", paymentId);
            if (savedBooking != null) {
                result.put("booking", savedBooking);
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "verified", false,
                    "error", "Payment verification failed: " + e.getMessage()
            ));
        }
    }

    private String hmacSha256Hex(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            String h = Integer.toHexString(0xff & b);
            if (h.length() == 1) hex.append('0');
            hex.append(h);
        }
        return hex.toString();
    }
}
