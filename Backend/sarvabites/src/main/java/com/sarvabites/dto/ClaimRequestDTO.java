package com.sarvabites.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClaimRequestDTO {
    private Long id;
    private String appName;
    private String location;
    private String complaintType;
    private String status;
    private BigDecimal claimAmount;
    private LocalDateTime requestDate;
    private LocalDateTime processedDate;
    private String rejectionReason;
    private Long userId;
    
    // Constructors
    public ClaimRequestDTO() {}
    
    public ClaimRequestDTO(String appName, String location, String complaintType) {
        this.appName = appName;
        this.location = location;
        this.complaintType = complaintType;
    }
    
    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getComplaintType() { return complaintType; }
    public void setComplaintType(String complaintType) { this.complaintType = complaintType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public BigDecimal getClaimAmount() { return claimAmount; }
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }
    
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
    
    public LocalDateTime getProcessedDate() { return processedDate; }
    public void setProcessedDate(LocalDateTime processedDate) { this.processedDate = processedDate; }
    
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}