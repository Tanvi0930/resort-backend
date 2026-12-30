package com.resorthub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "commission_settings")
public class CommissionSettings {

    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private double adminCommissionPercent = 20.0;

    @Column(nullable = false)
    private double ownerCommissionPercent = 80.0;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public CommissionSettings() {}

    public CommissionSettings(double adminCommissionPercent) {
        setAdminCommissionPercent(adminCommissionPercent);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public double getAdminCommissionPercent() { return adminCommissionPercent; }

    public void setAdminCommissionPercent(double adminCommissionPercent) {
        this.adminCommissionPercent = adminCommissionPercent;
        this.ownerCommissionPercent = 100.0 - adminCommissionPercent;
        this.updatedAt = LocalDateTime.now();
    }

    public double getOwnerCommissionPercent() { return ownerCommissionPercent; }
    public void setOwnerCommissionPercent(double ownerCommissionPercent) { this.ownerCommissionPercent = ownerCommissionPercent; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
