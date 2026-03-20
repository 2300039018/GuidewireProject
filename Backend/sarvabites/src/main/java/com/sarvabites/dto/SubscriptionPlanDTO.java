package com.sarvabites.dto;

import java.math.BigDecimal;

public class SubscriptionPlanDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String duration;
    private String features;
    private int coverageAmount;
    private boolean active;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    
    public int getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(int coverageAmount) { this.coverageAmount = coverageAmount; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}