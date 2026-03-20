package com.sarvabites.service;

import com.sarvabites.dto.SubscriptionPlanDTO;
import com.sarvabites.dto.UserDTO;
import com.sarvabites.entity.SubscriptionPlan;
import com.sarvabites.entity.User;
import com.sarvabites.repository.SubscriptionPlanRepository;
import com.sarvabites.repository.UserRepository;
import com.sarvabites.repository.ClaimRequestRepository;
import com.sarvabites.repository.RegisteredAppRepository;
import com.sarvabites.dto.ClaimRequestDTO;
import com.sarvabites.dto.RegisteredAppDTO;
import com.sarvabites.entity.ClaimRequest;
import com.sarvabites.entity.RegisteredApp;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;
    private final ClaimRequestRepository claimRequestRepository;
    private final RegisteredAppRepository registeredAppRepository;

    public AdminService(UserRepository userRepository, 
                        SubscriptionPlanRepository planRepository,
                        ClaimRequestRepository claimRequestRepository,
                        RegisteredAppRepository registeredAppRepository) {
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.claimRequestRepository = claimRequestRepository;
        this.registeredAppRepository = registeredAppRepository;
    }

    // Statistics Methods
    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getVerifiedUsers() {
        return userRepository.countByRole("user");
    }

    public long getTotalPlans() {
        return planRepository.count();
    }

    public long getActiveSubscriptions() {
        return userRepository.findByRole("user").stream()
                .filter(User::isVerified)
                .filter(u -> u.getSubscriptionEndDate() != null && 
                       u.getSubscriptionEndDate().isAfter(LocalDateTime.now()))
                .count();
    }

    public Map<String, Long> getUsersBySubscription() {
        Map<String, Long> result = new HashMap<>();
        List<Object[]> counts = userRepository.countBySubscriptionType();
        
        for (Object[] count : counts) {
            String type = (String) count[0];
            Long num = (Long) count[1];
            result.put(type != null ? type : "No Subscription", num);
        }
        
        return result;
    }

    // User Management Methods
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getRecentUsers(int limit) {
        return userRepository.findAll().stream()
                .sorted((u1, u2) -> u2.getRegisteredDate().compareTo(u1.getRegisteredDate()))
                .limit(limit)
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToUserDTO(user);
    }

    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setName(userDTO.getName());
        user.setPhone(userDTO.getPhone());
        user.setVerified(userDTO.isVerified());
        user.setActive(userDTO.isActive());
        
        if (userDTO.getSubscriptionType() != null) {
            user.setSubscriptionType(userDTO.getSubscriptionType());
        }
        
        User updatedUser = userRepository.save(user);
        return convertToUserDTO(updatedUser);
    }

    public Map<String, String> deleteUser(Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            userRepository.deleteById(id);
            response.put("status", "success");
            response.put("message", "User deleted successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error deleting user");
        }
        return response;
    }

    public Map<String, String> toggleUserStatus(Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            user.setActive(!user.isActive());
            userRepository.save(user);
            response.put("status", "success");
            response.put("message", "User status updated successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error updating user status");
        }
        return response;
    }

    // Plan Management Methods
    public List<SubscriptionPlanDTO> getAllPlans() {
        return planRepository.findAll().stream()
                .map(this::convertToPlanDTO)
                .collect(Collectors.toList());
    }

    public SubscriptionPlanDTO getPlanById(Long id) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        return convertToPlanDTO(plan);
    }

    public SubscriptionPlanDTO createPlan(SubscriptionPlanDTO planDTO) {
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setName(planDTO.getName());
        plan.setDescription(planDTO.getDescription());
        plan.setPrice(planDTO.getPrice());
        plan.setDuration(planDTO.getDuration());
        plan.setFeatures(planDTO.getFeatures());
        plan.setCoverageAmount(planDTO.getCoverageAmount());
        plan.setActive(true);
        
        SubscriptionPlan savedPlan = planRepository.save(plan);
        return convertToPlanDTO(savedPlan);
    }

    public SubscriptionPlanDTO updatePlan(Long id, SubscriptionPlanDTO planDTO) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        plan.setName(planDTO.getName());
        plan.setDescription(planDTO.getDescription());
        plan.setPrice(planDTO.getPrice());
        plan.setDuration(planDTO.getDuration());
        plan.setFeatures(planDTO.getFeatures());
        plan.setCoverageAmount(planDTO.getCoverageAmount());
        
        SubscriptionPlan updatedPlan = planRepository.save(plan);
        return convertToPlanDTO(updatedPlan);
    }

    public Map<String, String> deletePlan(Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            planRepository.deleteById(id);
            response.put("status", "success");
            response.put("message", "Plan deleted successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error deleting plan");
        }
        return response;
    }

    public Map<String, String> togglePlanStatus(Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            SubscriptionPlan plan = planRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan not found"));
            plan.setActive(!plan.isActive());
            planRepository.save(plan);
            response.put("status", "success");
            response.put("message", "Plan status updated successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error updating plan status");
        }
        return response;
    }

    // App Approval Methods
    public List<RegisteredAppDTO> getAllRegisteredApps() {
        return registeredAppRepository.findAll().stream()
                .map(this::convertToRegisteredAppDTO)
                .collect(Collectors.toList());
    }

    public Map<String, String> approveApp(Long appId, Long adminId) {
        Map<String, String> response = new HashMap<>();
        try {
            RegisteredApp app = registeredAppRepository.findById(appId)
                    .orElseThrow(() -> new RuntimeException("App not found"));
            
            app.setStatus("VERIFIED");
            registeredAppRepository.save(app);
            
            response.put("status", "success");
            response.put("message", "App verified successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error verifying app");
        }
        return response;
    }

    public Map<String, String> rejectApp(Long appId, Long adminId, String reason) {
        Map<String, String> response = new HashMap<>();
        try {
            RegisteredApp app = registeredAppRepository.findById(appId)
                    .orElseThrow(() -> new RuntimeException("App not found"));
            
            app.setStatus("REJECTED");
            registeredAppRepository.save(app);
            
            response.put("status", "success");
            response.put("message", "App rejected successfully");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error rejecting app");
        }
        return response;
    }

    // Claims Methods
    public List<ClaimRequestDTO> getAllClaims() {
        return claimRequestRepository.findAll().stream()
                .map(this::convertToClaimRequestDTO)
                .collect(Collectors.toList());
    }

    // Conversion Methods
    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());
        dto.setVerified(user.isVerified());
        dto.setRole(user.getRole());
        dto.setRegisteredDate(user.getRegisteredDate());
        dto.setSubscriptionType(user.getSubscriptionType());
        dto.setSubscriptionEndDate(user.getSubscriptionEndDate());
        dto.setActive(user.isActive());
        return dto;
    }

    private SubscriptionPlanDTO convertToPlanDTO(SubscriptionPlan plan) {
        SubscriptionPlanDTO dto = new SubscriptionPlanDTO();
        dto.setId(plan.getId());
        dto.setName(plan.getName());
        dto.setDescription(plan.getDescription());
        dto.setPrice(plan.getPrice());
        dto.setDuration(plan.getDuration());
        dto.setFeatures(plan.getFeatures());
        dto.setCoverageAmount(plan.getCoverageAmount());
        dto.setActive(plan.isActive());
        return dto;
    }

    private RegisteredAppDTO convertToRegisteredAppDTO(RegisteredApp app) {
        RegisteredAppDTO dto = new RegisteredAppDTO();
        dto.setId(app.getId());
        dto.setUserId(app.getUserId());
        dto.setAppName(app.getAppName());
        dto.setRegisteredId(app.getRegisteredId());
        dto.setStatus(app.getStatus());
        dto.setLinkedDate(app.getLinkedDate());
        
        // Set app icon based on name
        Map<String, String> appIcons = new HashMap<>();
        appIcons.put("Zomato", "🍕");
        appIcons.put("Swiggy", "🍔");
        appIcons.put("Rapido", "🛵");
        appIcons.put("Zepto", "🚀");
        appIcons.put("Amazon", "📦");
        dto.setAppIcon(appIcons.getOrDefault(app.getAppName(), "📱"));
        
        return dto;
    }
    
    private ClaimRequestDTO convertToClaimRequestDTO(ClaimRequest claim) {
        ClaimRequestDTO dto = new ClaimRequestDTO();
        dto.setId(claim.getId());
        dto.setUserId(claim.getUserId());
        dto.setAppName(claim.getAppName());
        dto.setLocation(claim.getLocation());
        dto.setComplaintType(claim.getComplaintType());
        dto.setStatus(claim.getStatus());
        dto.setClaimAmount(claim.getClaimAmount());
        dto.setRequestDate(claim.getRequestDate());
        dto.setProcessedDate(claim.getProcessedDate());
        dto.setRejectionReason(claim.getRejectionReason());
        return dto;
    }
}