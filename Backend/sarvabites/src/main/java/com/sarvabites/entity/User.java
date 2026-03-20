package com.sarvabites.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "phone")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    @Column(nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String phone;
    
    private String password;
    
    private boolean verified;
    
    private String role = "user";
    
    private LocalDateTime registeredDate;
    
    private String subscriptionType;
    
    private LocalDateTime subscriptionEndDate;
    
    private boolean active = true;
    
    // New fields for wallet and financial tracking
    @Column(precision = 10, scale = 2)
    private BigDecimal walletBalance = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalClaimsReceived = BigDecimal.ZERO;
    
    @ManyToOne
    @JoinColumn(name = "subscription_plan_id")
    private SubscriptionPlan subscriptionPlan;
    
    private String address;
    private String city;
    private String state;
    private String pincode;
    
    private LocalDateTime lastClaimDate;
    private int totalClaimsSubmitted = 0;
    private int successfulClaims = 0;

    // Constructors
    public User() {
        this.walletBalance = BigDecimal.ZERO;
        this.totalClaimsReceived = BigDecimal.ZERO;
        this.registeredDate = LocalDateTime.now();
    }
    
    public User(String name, String username, String phone, String password) {
        this.name = name;
        this.username = username;
        this.phone = phone;
        this.password = password;
        this.walletBalance = BigDecimal.ZERO;
        this.totalClaimsReceived = BigDecimal.ZERO;
        this.registeredDate = LocalDateTime.now();
        this.verified = false;
        this.active = true;
        this.role = "user";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isVerified() {
        return verified;
    }
    
    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public LocalDateTime getRegisteredDate() {
        return registeredDate;
    }
    
    public void setRegisteredDate(LocalDateTime registeredDate) {
        this.registeredDate = registeredDate;
    }
    
    public String getSubscriptionType() {
        return subscriptionType;
    }
    
    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
    
    public LocalDateTime getSubscriptionEndDate() {
        return subscriptionEndDate;
    }
    
    public void setSubscriptionEndDate(LocalDateTime subscriptionEndDate) {
        this.subscriptionEndDate = subscriptionEndDate;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public BigDecimal getWalletBalance() {
        return walletBalance;
    }
    
    public void setWalletBalance(BigDecimal walletBalance) {
        this.walletBalance = walletBalance;
    }
    
    public BigDecimal getTotalClaimsReceived() {
        return totalClaimsReceived;
    }
    
    public void setTotalClaimsReceived(BigDecimal totalClaimsReceived) {
        this.totalClaimsReceived = totalClaimsReceived;
    }
    
    public SubscriptionPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }
    
    public void setSubscriptionPlan(SubscriptionPlan subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
        if (subscriptionPlan != null) {
            this.subscriptionType = subscriptionPlan.getName();
        }
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getPincode() {
        return pincode;
    }
    
    public void setPincode(String pincode) {
        this.pincode = pincode;
    }
    
    public LocalDateTime getLastClaimDate() {
        return lastClaimDate;
    }
    
    public void setLastClaimDate(LocalDateTime lastClaimDate) {
        this.lastClaimDate = lastClaimDate;
    }
    
    public int getTotalClaimsSubmitted() {
        return totalClaimsSubmitted;
    }
    
    public void setTotalClaimsSubmitted(int totalClaimsSubmitted) {
        this.totalClaimsSubmitted = totalClaimsSubmitted;
    }
    
    public int getSuccessfulClaims() {
        return successfulClaims;
    }
    
    public void setSuccessfulClaims(int successfulClaims) {
        this.successfulClaims = successfulClaims;
    }
    
    // Helper methods
    public void addToWallet(BigDecimal amount) {
        if (this.walletBalance == null) {
            this.walletBalance = BigDecimal.ZERO;
        }
        this.walletBalance = this.walletBalance.add(amount);
        this.totalClaimsReceived = this.totalClaimsReceived.add(amount);
    }
    
    public boolean deductFromWallet(BigDecimal amount) {
        if (this.walletBalance == null) {
            this.walletBalance = BigDecimal.ZERO;
        }
        if (this.walletBalance.compareTo(amount) >= 0) {
            this.walletBalance = this.walletBalance.subtract(amount);
            return true;
        }
        return false;
    }
    
    public boolean canClaimToday() {
        if (lastClaimDate == null) {
            return true;
        }
        LocalDateTime today = LocalDateTime.now();
        return !lastClaimDate.toLocalDate().equals(today.toLocalDate());
    }
    
    public boolean hasActiveSubscription() {
        if (subscriptionEndDate == null) {
            return false;
        }
        return subscriptionEndDate.isAfter(LocalDateTime.now());
    }
    
    public void incrementClaimsSubmitted() {
        this.totalClaimsSubmitted++;
        this.lastClaimDate = LocalDateTime.now();
    }
    
    public void incrementSuccessfulClaims() {
        this.successfulClaims++;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", verified=" + verified +
                ", active=" + active +
                ", walletBalance=" + walletBalance +
                '}';
    }
}