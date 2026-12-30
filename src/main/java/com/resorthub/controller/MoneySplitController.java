package com.resorthub.controller;

import com.resorthub.model.CommissionSettings;
import com.resorthub.model.CommissionTransaction;
import com.resorthub.service.MoneySplitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/money-split")
public class MoneySplitController {

    private final MoneySplitService moneySplitService;

    public MoneySplitController(MoneySplitService moneySplitService) {
        this.moneySplitService = moneySplitService;
    }

    @GetMapping("/settings")
    public ResponseEntity<?> getSettings() {
        CommissionSettings settings = moneySplitService.getOrCreateSettings();
        return ResponseEntity.ok(settings);
    }

    @PutMapping("/settings")
    public ResponseEntity<?> updateSettings(@RequestBody Map<String, Object> body) {
        try {
            Object raw = body.get("adminCommissionPercent");
            if (raw == null) return ResponseEntity.badRequest().body(Map.of("message", "adminCommissionPercent is required"));
            double adminPercent = Double.parseDouble(raw.toString());
            CommissionSettings settings = moneySplitService.updateAdminCommissionPercent(adminPercent);
            return ResponseEntity.ok(settings);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Failed to update settings"));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary() {
        return ResponseEntity.ok(moneySplitService.getSummary());
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(moneySplitService.getTransactions(from, to, status));
    }

    @PostMapping("/sync")
    public ResponseEntity<?> sync() {
        return ResponseEntity.ok(moneySplitService.syncTransactions());
    }

    @PutMapping("/transactions/{id}/settlement")
    public ResponseEntity<?> updateSettlement(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String settlementStatus = body.get("settlementStatus");
            CommissionTransaction tx = moneySplitService.updateSettlementStatus(id, settlementStatus);
            return ResponseEntity.ok(tx);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
