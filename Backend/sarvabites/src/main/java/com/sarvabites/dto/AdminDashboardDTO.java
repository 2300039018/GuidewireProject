package com.sarvabites.dto;

import java.util.List;
import java.util.Map;

public class AdminDashboardDTO {
    private long totalUsers;
    private long verifiedUsers;
    private long totalPlans;
    private long activeSubscriptions;
    private Map<String, Long> usersBySubscription;
    private List<UserDTO> recentUsers;
    private List<SubscriptionPlanDTO> plans;
    private WeatherDTO weather;

    // Getters and Setters
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    
    public long getVerifiedUsers() { return verifiedUsers; }
    public void setVerifiedUsers(long verifiedUsers) { this.verifiedUsers = verifiedUsers; }
    
    public long getTotalPlans() { return totalPlans; }
    public void setTotalPlans(long totalPlans) { this.totalPlans = totalPlans; }
    
    public long getActiveSubscriptions() { return activeSubscriptions; }
    public void setActiveSubscriptions(long activeSubscriptions) { this.activeSubscriptions = activeSubscriptions; }
    
    public Map<String, Long> getUsersBySubscription() { return usersBySubscription; }
    public void setUsersBySubscription(Map<String, Long> usersBySubscription) { this.usersBySubscription = usersBySubscription; }
    
    public List<UserDTO> getRecentUsers() { return recentUsers; }
    public void setRecentUsers(List<UserDTO> recentUsers) { this.recentUsers = recentUsers; }
    
    public List<SubscriptionPlanDTO> getPlans() { return plans; }
    public void setPlans(List<SubscriptionPlanDTO> plans) { this.plans = plans; }
    
    public WeatherDTO getWeather() { return weather; }
    public void setWeather(WeatherDTO weather) { this.weather = weather; }
}