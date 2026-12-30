package com.resorthub.service;

import com.resorthub.model.Booking;
import com.resorthub.model.CommissionSettings;
import com.resorthub.model.CommissionTransaction;
import com.resorthub.repository.BookingRepository;
import com.resorthub.repository.CommissionSettingsRepository;
import com.resorthub.repository.CommissionTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MoneySplitService {

    private final CommissionSettingsRepository settingsRepository;
    private final CommissionTransactionRepository transactionRepository;
    private final BookingRepository bookingRepository;

    public MoneySplitService(CommissionSettingsRepository settingsRepository,
                             CommissionTransactionRepository transactionRepository,
                             BookingRepository bookingRepository) {
        this.settingsRepository = settingsRepository;
        this.transactionRepository = transactionRepository;
        this.bookingRepository = bookingRepository;
    }

    public CommissionSettings getOrCreateSettings() {
        return settingsRepository.findById(1L).orElseGet(() -> settingsRepository.save(new CommissionSettings(20.0)));
    }

    @Transactional
    public CommissionSettings updateAdminCommissionPercent(double adminPercent) {
        if (adminPercent < 0 || adminPercent > 100) {
            throw new IllegalArgumentException("Commission percentage must be between 0 and 100");
        }
        CommissionSettings settings = getOrCreateSettings();
        settings.setAdminCommissionPercent(round2(adminPercent));
        settings.setOwnerCommissionPercent(round2(100.0 - adminPercent));
        settings = settingsRepository.save(settings);

        // Recalculate only non-settled pending/failed transactions; completed settled records remain as historical.
        List<CommissionTransaction> txs = transactionRepository.findAll();
        for (CommissionTransaction tx : txs) {
            if ("Completed".equalsIgnoreCase(tx.getSettlementStatus())) continue;
            if ("Failed".equalsIgnoreCase(tx.getPaymentStatus()) || "Cancelled".equalsIgnoreCase(tx.getPaymentStatus())) continue;
            applySplit(tx, tx.getTotalBookingAmount(), settings.getAdminCommissionPercent());
            transactionRepository.save(tx);
        }
        return settings;
    }

    @Transactional
    public List<CommissionTransaction> syncTransactions() {
        CommissionSettings settings = getOrCreateSettings();
        List<Booking> bookings = bookingRepository.findAll();
        for (Booking booking : bookings) {
            if (booking.getId() == null) continue;
            String status = normalizeStatus(booking.getStatus());
            if ("Cancelled".equalsIgnoreCase(status) || "Failed".equalsIgnoreCase(status)) {
                // If a transaction exists, mark failed/cancelled and zero earnings impact; do not create new duplicates.
                Optional<CommissionTransaction> existingOpt = transactionRepository.findByBookingId(booking.getId());
                if (existingOpt.isPresent()) {
                    CommissionTransaction tx = existingOpt.get();
                    tx.setCustomerName(booking.getGuestName());
                    tx.setResortName(booking.getResortName());
                    tx.setBookingDate(booking.getDate());
                    tx.setTotalBookingAmount(round2(booking.getAmount()));
                    tx.setPaymentStatus("Failed".equalsIgnoreCase(status) ? "Failed" : "Failed");
                    if (!"Completed".equalsIgnoreCase(tx.getSettlementStatus())) {
                        tx.setSettlementStatus("Pending");
                    }
                    // keep amounts as historical record? better set to 0 for cancelled/failed to avoid earnings counting
                    tx.setAdminCommissionPercent(settings.getAdminCommissionPercent());
                    tx.setOwnerCommissionPercent(round2(100.0 - settings.getAdminCommissionPercent()));
                    tx.setAdminCommissionAmount(0.0);
                    tx.setOwnerShareAmount(0.0);
                    transactionRepository.save(tx);
                }
                continue;
            }

            // Only calculate for successful payment confirmation (Confirmed/Completed) and Pending bookings.
            if (!isEligibleStatus(status)) continue;

            Optional<CommissionTransaction> existingOpt = transactionRepository.findByBookingId(booking.getId());
            CommissionTransaction tx = existingOpt.orElseGet(CommissionTransaction::new);
            tx.setBookingId(booking.getId());
            tx.setCustomerName(booking.getGuestName());
            tx.setResortName(booking.getResortName());
            tx.setBookingDate(booking.getDate());
            tx.setTotalBookingAmount(round2(booking.getAmount()));

            String paymentStatus = mapPaymentStatus(status);
            tx.setPaymentStatus(paymentStatus);
            if (tx.getSettlementStatus() == null || tx.getSettlementStatus().isBlank()) {
                tx.setSettlementStatus("Completed".equals(paymentStatus) ? "Pending" : "Pending");
            }
            // if already settled, don't recalculate amounts
            if (!"Completed".equalsIgnoreCase(tx.getSettlementStatus())) {
                applySplit(tx, booking.getAmount(), settings.getAdminCommissionPercent());
            } else if (tx.getAdminCommissionAmount() == 0 && tx.getOwnerShareAmount() == 0 && booking.getAmount() > 0) {
                // safety: settled but missing amounts
                applySplit(tx, booking.getAmount(), settings.getAdminCommissionPercent());
            }

            // if status became completed from pending, keep settlement pending for owner payout
            if ("Completed".equals(paymentStatus) && !"Completed".equalsIgnoreCase(tx.getSettlementStatus())) {
                tx.setSettlementStatus("Pending");
            }
            // if pending, settlement pending
            if ("Pending".equals(paymentStatus)) {
                tx.setSettlementStatus("Pending");
            }

            transactionRepository.save(tx);
        }
        return transactionRepository.findAllByOrderByIdDesc();
    }

    public List<CommissionTransaction> getTransactions(String from, String to, String status) {
        syncTransactions();
        List<CommissionTransaction> all = transactionRepository.findAllByOrderByIdDesc();
        return all.stream().filter(tx -> {
            if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status)) {
                if (!status.equalsIgnoreCase(tx.getPaymentStatus())) return false;
            }
            // date filtering: bookingDate stored as string (existing format like "25 Jul 2026" or yyyy-MM-dd)
            if ((from != null && !from.isBlank()) || (to != null && !to.isBlank())) {
                java.time.LocalDate d = parseDate(tx.getBookingDate());
                if (d == null) return false;
                if (from != null && !from.isBlank()) {
                    java.time.LocalDate f = java.time.LocalDate.parse(from);
                    if (d.isBefore(f)) return false;
                }
                if (to != null && !to.isBlank()) {
                    java.time.LocalDate t = java.time.LocalDate.parse(to);
                    if (d.isAfter(t)) return false;
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getSummary() {
        syncTransactions();
        List<CommissionTransaction> all = transactionRepository.findAll();
        double totalRevenue = 0;
        double adminEarnings = 0;
        double ownerEarnings = 0;
        double pendingOwnerPayments = 0;
        double completedSettlements = 0;
        int totalBookings = 0;

        for (CommissionTransaction tx : all) {
            if ("Failed".equalsIgnoreCase(tx.getPaymentStatus())) continue;
            totalBookings++;
            totalRevenue += tx.getTotalBookingAmount();
            if ("Completed".equalsIgnoreCase(tx.getPaymentStatus())) {
                adminEarnings += tx.getAdminCommissionAmount();
                ownerEarnings += tx.getOwnerShareAmount();
                if ("Completed".equalsIgnoreCase(tx.getSettlementStatus())) {
                    completedSettlements += tx.getOwnerShareAmount();
                } else {
                    pendingOwnerPayments += tx.getOwnerShareAmount();
                }
            }
            // Pending payments are not counted as earnings yet
        }

        CommissionSettings settings = getOrCreateSettings();
        Map<String, Object> map = new HashMap<>();
        map.put("totalRevenue", round2(totalRevenue));
        map.put("totalBookings", totalBookings);
        map.put("adminTotalEarnings", round2(adminEarnings));
        map.put("ownerTotalEarnings", round2(ownerEarnings));
        map.put("pendingOwnerPayments", round2(pendingOwnerPayments));
        map.put("completedSettlements", round2(completedSettlements));
        map.put("adminCommissionPercent", settings.getAdminCommissionPercent());
        map.put("ownerCommissionPercent", settings.getOwnerCommissionPercent());
        return map;
    }

    @Transactional
    public CommissionTransaction updateSettlementStatus(Long id, String settlementStatus) {
        CommissionTransaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        if (!"Pending".equalsIgnoreCase(settlementStatus) && !"Completed".equalsIgnoreCase(settlementStatus)) {
            throw new IllegalArgumentException("Invalid settlement status");
        }
        if (!"Completed".equalsIgnoreCase(tx.getPaymentStatus())) {
            throw new IllegalArgumentException("Only completed payments can be settled");
        }
        tx.setSettlementStatus(capitalize(settlementStatus));
        return transactionRepository.save(tx);
    }

    private void applySplit(CommissionTransaction tx, double totalAmount, double adminPercent) {
        double adminAmount = round2(totalAmount * adminPercent / 100.0);
        double ownerAmount = round2(totalAmount - adminAmount);
        tx.setAdminCommissionPercent(round2(adminPercent));
        tx.setOwnerCommissionPercent(round2(100.0 - adminPercent));
        tx.setAdminCommissionAmount(adminAmount);
        tx.setOwnerShareAmount(ownerAmount);
    }

    private boolean isEligibleStatus(String status) {
        if (status == null) return false;
        return "Confirmed".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status) || "Pending".equalsIgnoreCase(status);
    }

    private String mapPaymentStatus(String bookingStatus) {
        if ("Confirmed".equalsIgnoreCase(bookingStatus) || "Completed".equalsIgnoreCase(bookingStatus)) return "Completed";
        if ("Pending".equalsIgnoreCase(bookingStatus)) return "Pending";
        return "Failed";
    }

    private String normalizeStatus(String status) {
        return status == null ? "" : status.trim();
    }

    private String capitalize(String s) {
        if (s == null || s.isBlank()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private java.time.LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return java.time.LocalDate.parse(dateStr); // yyyy-MM-dd
        } catch (Exception ignored) {}
        try {
            java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.ENGLISH);
            return java.time.LocalDate.parse(dateStr.trim(), f);
        } catch (Exception ignored) {}
        try {
            java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", java.util.Locale.ENGLISH);
            return java.time.LocalDate.parse(dateStr.trim(), f);
        } catch (Exception ignored) {}
        return null;
    }
}
