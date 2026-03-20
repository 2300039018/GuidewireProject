package com.sarvabites.dto;

import java.math.BigDecimal;
import java.util.List;

public class CustomerDashboardDTO {

    private UserDTO userProfile;
    private BigDecimal walletBalance;
    private BigDecimal totalClaimsReceived;
    private List<RegisteredAppDTO> registeredApps;

    private List<PlanDTO> availablePlans;     // ✅ FIXED
    private List<PlanDTO> purchasedPlans;     // ✅ FIXED

    private List<ClaimRequestDTO> recentClaims;
    private List<TransactionDTO> recentTransactions;
    private List<LocationDTO> availableLocations;

    // Getters & Setters
    public UserDTO getUserProfile() { return userProfile; }
    public void setUserProfile(UserDTO userProfile) { this.userProfile = userProfile; }

    public BigDecimal getWalletBalance() { return walletBalance; }
    public void setWalletBalance(BigDecimal walletBalance) { this.walletBalance = walletBalance; }

    public BigDecimal getTotalClaimsReceived() { return totalClaimsReceived; }
    public void setTotalClaimsReceived(BigDecimal totalClaimsReceived) { this.totalClaimsReceived = totalClaimsReceived; }

    public List<RegisteredAppDTO> getRegisteredApps() { return registeredApps; }
    public void setRegisteredApps(List<RegisteredAppDTO> registeredApps) { this.registeredApps = registeredApps; }

    public List<PlanDTO> getAvailablePlans() { return availablePlans; }
    public void setAvailablePlans(List<PlanDTO> availablePlans) { this.availablePlans = availablePlans; }

    public List<PlanDTO> getPurchasedPlans() { return purchasedPlans; }
    public void setPurchasedPlans(List<PlanDTO> purchasedPlans) { this.purchasedPlans = purchasedPlans; }

    public List<ClaimRequestDTO> getRecentClaims() { return recentClaims; }
    public void setRecentClaims(List<ClaimRequestDTO> recentClaims) { this.recentClaims = recentClaims; }

    public List<TransactionDTO> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<TransactionDTO> recentTransactions) { this.recentTransactions = recentTransactions; }

    public List<LocationDTO> getAvailableLocations() { return availableLocations; }
    public void setAvailableLocations(List<LocationDTO> availableLocations) { this.availableLocations = availableLocations; }
}