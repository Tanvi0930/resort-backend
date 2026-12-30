package com.resorthub.controller;

import com.resorthub.model.Payment;
import com.resorthub.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;

    @Value("${razorpay.key.id:}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret:}")
    private String razorpayKeySecret;

    public PaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/config")
    public ResponseEntity<?> getConfig() {
        boolean configured = razorpayKeyId != null && !razorpayKeyId.isBlank() && razorpayKeySecret != null && !razorpayKeySecret.isBlank();
        boolean testMode = razorpayKeyId != null && razorpayKeyId.startsWith("rzp_test");
        return ResponseEntity.ok(Map.of(
                "keyId", razorpayKeyId == null ? "" : razorpayKeyId,
                "configured", configured,
                "testMode", testMode
        ));
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(paymentRepository.findAllByOrderByIdDesc());
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getByBooking(@PathVariable Long bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Payment not found")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Payment payment) {
        try {
            if (payment.getCurrency() == null || payment.getCurrency().isBlank()) {
                payment.setCurrency("INR");
            }
            if (payment.getPaymentStatus() == null || payment.getPaymentStatus().isBlank()) {
                payment.setPaymentStatus("CREATED");
            }
            // prevent duplicate razorpay payment id
            if (payment.getRazorpayPaymentId() != null && !payment.getRazorpayPaymentId().isBlank()) {
                var existing = paymentRepository.findByRazorpayPaymentId(payment.getRazorpayPaymentId());
                if (existing.isPresent()) {
                    return ResponseEntity.ok(existing.get());
                }
            }
            Payment saved = paymentRepository.save(payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to save payment"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Payment payment) {
        return paymentRepository.findById(id).<ResponseEntity<?>>map(existing -> {
            if (payment.getBookingId() != null) existing.setBookingId(payment.getBookingId());
            if (payment.getRazorpayOrderId() != null) existing.setRazorpayOrderId(payment.getRazorpayOrderId());
            if (payment.getRazorpayPaymentId() != null) existing.setRazorpayPaymentId(payment.getRazorpayPaymentId());
            if (payment.getRazorpaySignature() != null) existing.setRazorpaySignature(payment.getRazorpaySignature());
            if (payment.getAmount() != null) existing.setAmount(payment.getAmount());
            if (payment.getCurrency() != null) existing.setCurrency(payment.getCurrency());
            if (payment.getPaymentStatus() != null) existing.setPaymentStatus(payment.getPaymentStatus());
            if (payment.getPaymentMethod() != null) existing.setPaymentMethod(payment.getPaymentMethod());
            if (payment.getReceipt() != null) existing.setReceipt(payment.getReceipt());
            if (payment.getNotes() != null) existing.setNotes(payment.getNotes());
            return ResponseEntity.ok(paymentRepository.save(existing));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Payment not found")));
    }
}
