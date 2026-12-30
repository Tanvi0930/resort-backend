package com.resorthub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "commission_transactions")
public class CommissionTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false, unique = true)
    private Long bookingId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "resort_name")
    private String resortName;

    @Column(name = "total_booking_amount", nullable = false)
    private double totalBookingAmount;

    @Column(name = "admin_commission_percent", nullable = false)
    private double adminCommissionPercent;

    @Column(name = "owner_commission_percent", nullable = false)
    private double ownerCommissionPercent;

    @Column(name = "admin_commission_amount", nullable = false)
    private double adminCommissionAmount;

    @Column(name = "owner_share_amount", nullable = false)
    private double ownerShareAmount;

    @Column(name = "booking_date")
    private String bookingDate;

    @Column(name = "payment_status", nullable = false)
    private String paymentStatus; // Pending, Completed, Failed

    @Column(name = "settlement_status", nullable = false)
    private String settlementStatus; // Pending, Completed

    public CommissionTransaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getResortName() { return resortName; }
    public void setResortName(String resortName) { this.resortName = resortName; }

    public double getTotalBookingAmount() { return totalBookingAmount; }
    public void setTotalBookingAmount(double totalBookingAmount) { this.totalBookingAmount = totalBookingAmount; }

    public double getAdminCommissionPercent() { return adminCommissionPercent; }
    public void setAdminCommissionPercent(double adminCommissionPercent) { this.adminCommissionPercent = adminCommissionPercent; }

    public double getOwnerCommissionPercent() { return ownerCommissionPercent; }
    public void setOwnerCommissionPercent(double ownerCommissionPercent) { this.ownerCommissionPercent = ownerCommissionPercent; }

    public double getAdminCommissionAmount() { return adminCommissionAmount; }
    public void setAdminCommissionAmount(double adminCommissionAmount) { this.adminCommissionAmount = adminCommissionAmount; }

    public double getOwnerShareAmount() { return ownerShareAmount; }
    public void setOwnerShareAmount(double ownerShareAmount) { this.ownerShareAmount = ownerShareAmount; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getSettlementStatus() { return settlementStatus; }
    public void setSettlementStatus(String settlementStatus) { this.settlementStatus = settlementStatus; }
}
