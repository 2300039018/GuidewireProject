package com.sarvabites.controller;

import com.sarvabites.dto.*;
import com.sarvabites.service.CustomerService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/dashboard/{userId}")
    public CustomerDashboardDTO getDashboard(@PathVariable Long userId) {
        return customerService.getDashboardData(userId);
    }

    @PostMapping("/link-app/{userId}")
    public Map<String, String> linkApp(@PathVariable Long userId, @RequestBody LinkAppRequest request) {
        return customerService.linkApp(userId, request);
    }

    @PostMapping("/claim-request/{userId}")
    public Map<String, String> submitClaimRequest(@PathVariable Long userId, @RequestBody ClaimRequestDTO request) {
        return customerService.submitClaimRequest(userId, request);
    }

    @PostMapping("/withdraw/{userId}")
    public Map<String, String> withdrawMoney(@PathVariable Long userId, @RequestBody WithdrawalRequest request) {
        return customerService.withdrawMoney(userId, request);
    }

    @PostMapping("/buy-plan/{userId}/{planId}")
    public Map<String, String> buyPlan(@PathVariable Long userId, @PathVariable Long planId) {
        return customerService.buyPlan(userId, planId);
    }

    @GetMapping("/can-claim/{userId}")
    public Map<String, Boolean> canClaimToday(@PathVariable Long userId) {
        return customerService.canClaimToday(userId);
    }
    
    // Admin endpoints for claim processing
    @PostMapping("/admin/approve-claim/{claimId}/{adminId}")
    public Map<String, String> approveClaim(@PathVariable Long claimId, @PathVariable Long adminId) {
        return customerService.approveClaim(claimId, adminId);
    }
    
    @PostMapping("/admin/reject-claim/{claimId}/{adminId}")
    public Map<String, String> rejectClaim(@PathVariable Long claimId, @PathVariable Long adminId, @RequestParam String reason) {
        return customerService.rejectClaim(claimId, adminId, reason);
    }
}