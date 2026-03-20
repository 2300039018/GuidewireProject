package com.sarvabites.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RegisteredApp {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    
    private String appName;
    
    private String registeredId;
    
    private String status; // PENDING, VERIFIED, REJECTED
    
    private LocalDateTime linkedDate;
    
    private LocalDateTime verifiedDate;
    
    private String rejectionReason;
    
    private boolean isActive = true;
    
    private int claimCount; // Number of claims made through this app

    // Constructors
    public RegisteredApp() {}
    
    public RegisteredApp(Long userId, String appName, String registeredId) {
        this.userId = userId;
        this.appName = appName;
        this.registeredId = registeredId;
        this.status = "PENDING";
        this.linkedDate = LocalDateTime.now();
        this.claimCount = 0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getAppName() {
        return appName;
    }
    
    public void setAppName(String appName) {
        this.appName = appName;
    }
    
    public String getRegisteredId() {
        return registeredId;
    }
    
    public void setRegisteredId(String registeredId) {
        this.registeredId = registeredId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getLinkedDate() {
        return linkedDate;
    }
    
    public void setLinkedDate(LocalDateTime linkedDate) {
        this.linkedDate = linkedDate;
    }
    
    public LocalDateTime getVerifiedDate() {
        return verifiedDate;
    }
    
    public void setVerifiedDate(LocalDateTime verifiedDate) {
        this.verifiedDate = verifiedDate;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getClaimCount() {
        return claimCount;
    }
    
    public void setClaimCount(int claimCount) {
        this.claimCount = claimCount;
    }
    
    // Helper method
    public void incrementClaimCount() {
        this.claimCount++;
    }
}