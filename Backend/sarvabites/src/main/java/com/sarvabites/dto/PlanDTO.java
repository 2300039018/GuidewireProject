package com.sarvabites.dto;

import java.math.BigDecimal;

public class PlanDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String duration;
    private int coverageAmount;

    // Getters & Setters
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

    public int getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(int coverageAmount) { this.coverageAmount = coverageAmount; }
}