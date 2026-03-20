package com.sarvabites.controller;

import com.sarvabites.dto.*;
import com.sarvabites.service.AdminService;
import com.sarvabites.service.CustomerService;
import com.sarvabites.service.WeatherService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private final AdminService adminService;
    private final WeatherService weatherService;
    private final CustomerService customerService;

    public AdminController(AdminService adminService, WeatherService weatherService, CustomerService customerService) {
        this.adminService = adminService;
        this.weatherService = weatherService;
        this.customerService = customerService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardDTO getDashboardData() {
        AdminDashboardDTO dashboard = new AdminDashboardDTO();
        
        // Get statistics
        dashboard.setTotalUsers(adminService.getTotalUsers());
        dashboard.setVerifiedUsers(adminService.getVerifiedUsers());
        dashboard.setTotalPlans(adminService.getTotalPlans());
        dashboard.setActiveSubscriptions(adminService.getActiveSubscriptions());
        dashboard.setUsersBySubscription(adminService.getUsersBySubscription());
        
        // Get recent users
        dashboard.setRecentUsers(adminService.getRecentUsers(10));
        
        // Get all plans
        dashboard.setPlans(adminService.getAllPlans());
        
        // Get weather data
        dashboard.setWeather(weatherService.getWeatherForLocation("New York")); // You can make this dynamic
        
        return dashboard;
    }

    // User Management
    @GetMapping("/users")
    public List<UserDTO> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public UserDTO getUserById(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    @PutMapping("/users/{id}")
    public UserDTO updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return adminService.updateUser(id, userDTO);
    }

    @DeleteMapping("/users/{id}")
    public Map<String, String> deleteUser(@PathVariable Long id) {
        return adminService.deleteUser(id);
    }

    @PutMapping("/users/{id}/toggle-status")
    public Map<String, String> toggleUserStatus(@PathVariable Long id) {
        return adminService.toggleUserStatus(id);
    }

    // Subscription Plan Management
    @GetMapping("/plans")
    public List<SubscriptionPlanDTO> getAllPlans() {
        return adminService.getAllPlans();
    }

    @GetMapping("/plans/{id}")
    public SubscriptionPlanDTO getPlanById(@PathVariable Long id) {
        return adminService.getPlanById(id);
    }

    @PostMapping("/plans")
    public SubscriptionPlanDTO createPlan(@RequestBody SubscriptionPlanDTO planDTO) {
        return adminService.createPlan(planDTO);
    }

    @PutMapping("/plans/{id}")
    public SubscriptionPlanDTO updatePlan(@PathVariable Long id, @RequestBody SubscriptionPlanDTO planDTO) {
        return adminService.updatePlan(id, planDTO);
    }

    @DeleteMapping("/plans/{id}")
    public Map<String, String> deletePlan(@PathVariable Long id) {
        return adminService.deletePlan(id);
    }

    @PutMapping("/plans/{id}/toggle-status")
    public Map<String, String> togglePlanStatus(@PathVariable Long id) {
        return adminService.togglePlanStatus(id);
    }

    // App Link Approvals
    @GetMapping("/apps")
    public List<RegisteredAppDTO> getAllApps() {
        return adminService.getAllRegisteredApps();
    }

    @PostMapping("/apps/{appId}/approve/{adminId}")
    public Map<String, String> approveApp(@PathVariable Long appId, @PathVariable Long adminId) {
        return adminService.approveApp(appId, adminId);
    }

    @PostMapping("/apps/{appId}/reject/{adminId}")
    public Map<String, String> rejectApp(@PathVariable Long appId, @PathVariable Long adminId, @RequestParam(defaultValue = "") String reason) {
        return adminService.rejectApp(appId, adminId, reason);
    }

    // Claim Management
    @GetMapping("/claims")
    public List<ClaimRequestDTO> getAllClaims() {
        return adminService.getAllClaims();
    }

    @PostMapping("/approve-claim/{claimId}/{adminId}")
    public Map<String, String> approveClaim(@PathVariable Long claimId, @PathVariable Long adminId) {
        return customerService.approveClaim(claimId, adminId);
    }

    @PostMapping("/reject-claim/{claimId}/{adminId}")
    public Map<String, String> rejectClaim(@PathVariable Long claimId, @PathVariable Long adminId, @RequestParam String reason) {
        return customerService.rejectClaim(claimId, adminId, reason);
    }
}