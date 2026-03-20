package com.sarvabites.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String name;
    
    private String description;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal price;
    
    private String duration; // Monthly, Quarterly, Yearly
    
    @Column(length = 1000)
    private String features; // Comma separated features
    
    private int coverageAmount;
    
    private boolean active = true;
    
    private int popularity; // Number of users who bought this plan
    private String category; // Basic, Premium, Enterprise
    private int validityDays;

    // Constructors
    public SubscriptionPlan() {}

    public SubscriptionPlan(String name, String description, BigDecimal price, String duration, String features, int coverageAmount) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.features = features;
        this.coverageAmount = coverageAmount;
        this.active = true;
        this.popularity = 0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public String getFeatures() {
        return features;
    }
    
    public void setFeatures(String features) {
        this.features = features;
    }
    
    public int getCoverageAmount() {
        return coverageAmount;
    }
    
    public void setCoverageAmount(int coverageAmount) {
        this.coverageAmount = coverageAmount;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public int getPopularity() {
        return popularity;
    }
    
    public void setPopularity(int popularity) {
        this.popularity = popularity;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public int getValidityDays() {
        return validityDays;
    }
    
    public void setValidityDays(int validityDays) {
        this.validityDays = validityDays;
    }
    
    // Helper method
    public void incrementPopularity() {
        this.popularity++;
    }
}