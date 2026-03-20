package com.sarvabites.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class ClaimRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    
    private Long registeredAppId;
    
    private String appName;
    
    private String location;
    
    private String complaintType; // Heavy Rain, Storm, Flood
    
    private String status; // PENDING, APPROVED, REJECTED
    
    @Column(precision = 10, scale = 2)
    private BigDecimal claimAmount = new BigDecimal("500");
    
    private LocalDateTime requestDate;
    
    private LocalDateTime processedDate;
    
    private String rejectionReason;
    
    private Long processedBy; // Admin ID who processed this claim
    
    private String description;
    
    private String severity; // Low, Medium, High, Critical
    
    private String proofImage; // URL to uploaded image

    // Constructors
    public ClaimRequest() {}
    
    public ClaimRequest(Long userId, String appName, String location, String complaintType) {
        this.userId = userId;
        this.appName = appName;
        this.location = location;
        this.complaintType = complaintType;
        this.status = "PENDING";
        this.requestDate = LocalDateTime.now();
        this.claimAmount = new BigDecimal("500");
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
    
    public Long getRegisteredAppId() {
        return registeredAppId;
    }
    
    public void setRegisteredAppId(Long registeredAppId) {
        this.registeredAppId = registeredAppId;
    }
    
    public String getAppName() {
        return appName;
    }
    
    public void setAppName(String appName) {
        this.appName = appName;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getComplaintType() {
        return complaintType;
    }
    
    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public BigDecimal getClaimAmount() {
        return claimAmount;
    }
    
    public void setClaimAmount(BigDecimal claimAmount) {
        this.claimAmount = claimAmount;
    }
    
    public LocalDateTime getRequestDate() {
        return requestDate;
    }
    
    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }
    
    public LocalDateTime getProcessedDate() {
        return processedDate;
    }
    
    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public Long getProcessedBy() {
        return processedBy;
    }
    
    public void setProcessedBy(Long processedBy) {
        this.processedBy = processedBy;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getSeverity() {
        return severity;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    
    public String getProofImage() {
        return proofImage;
    }
    
    public void setProofImage(String proofImage) {
        this.proofImage = proofImage;
    }
}