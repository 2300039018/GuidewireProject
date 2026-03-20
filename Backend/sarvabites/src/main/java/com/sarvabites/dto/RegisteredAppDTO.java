package com.sarvabites.dto;

import java.time.LocalDateTime;

public class RegisteredAppDTO {
    private Long id;
    private String appName;
    private String appIcon;
    private String registeredId;
    private String status; // VERIFIED, PENDING, REJECTED
    private LocalDateTime linkedDate;
    private Long userId;
    
    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
    
    public String getAppIcon() { return appIcon; }
    public void setAppIcon(String appIcon) { this.appIcon = appIcon; }
    
    public String getRegisteredId() { return registeredId; }
    public void setRegisteredId(String registeredId) { this.registeredId = registeredId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getLinkedDate() { return linkedDate; }
    public void setLinkedDate(LocalDateTime linkedDate) { this.linkedDate = linkedDate; }
}