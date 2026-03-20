package com.sarvabites.service;

import com.sarvabites.dto.*;
import com.sarvabites.entity.*;
import com.sarvabites.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final UserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;
    private final WalletTransactionRepository transactionRepository;
    private final RegisteredAppRepository registeredAppRepository;
    private final ClaimRequestRepository claimRequestRepository;

    // Available apps for linking
    private static final List<String> AVAILABLE_APPS = Arrays.asList("Zomato", "Swiggy", "Rapido", "Zepto", "Amazon");
    
    // Available locations
    private static final List<LocationDTO> AVAILABLE_LOCATIONS = Arrays.asList(
        new LocationDTO("Mumbai", "Maharashtra"),
        new LocationDTO("Delhi", "Delhi"),
        new LocationDTO("Bangalore", "Karnataka"),
        new LocationDTO("Hyderabad", "Telangana"),
        new LocationDTO("Chennai", "Tamil Nadu"),
        new LocationDTO("Kolkata", "West Bengal"),
        new LocationDTO("Pune", "Maharashtra"),
        new LocationDTO("Ahmedabad", "Gujarat")
    );

    public CustomerService(UserRepository userRepository, 
                          SubscriptionPlanRepository planRepository,
                          WalletTransactionRepository transactionRepository,
                          RegisteredAppRepository registeredAppRepository,
                          ClaimRequestRepository claimRequestRepository) {
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.transactionRepository = transactionRepository;
        this.registeredAppRepository = registeredAppRepository;
        this.claimRequestRepository = claimRequestRepository;
    }

    public CustomerDashboardDTO getDashboardData(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        CustomerDashboardDTO dashboard = new CustomerDashboardDTO();
        
        // User profile
        dashboard.setUserProfile(convertToUserDTO(user));
        
        // Wallet balance and claims
        dashboard.setWalletBalance(user.getWalletBalance() != null ? user.getWalletBalance() : BigDecimal.ZERO);
        dashboard.setTotalClaimsReceived(user.getTotalClaimsReceived() != null ? user.getTotalClaimsReceived() : BigDecimal.ZERO);
        
        // Registered apps
        List<RegisteredApp> apps = registeredAppRepository.findByUserId(userId);
        dashboard.setRegisteredApps(apps.stream()
                .map(this::convertToRegisteredAppDTO)
                .collect(Collectors.toList()));
        
        // Available plans (only active ones)
        List<SubscriptionPlan> activePlans = planRepository.findByActiveTrue();
        dashboard.setAvailablePlans(activePlans.stream()
                .map(this::convertToSimplePlanDTO)
                .collect(Collectors.toList()));
        
        // Purchased plans (from user's subscriptions)
        List<PlanDTO> purchasedPlans = new ArrayList<>();
        if (user.getSubscriptionPlan() != null) {
            purchasedPlans.add(convertToSimplePlanDTO(user.getSubscriptionPlan()));
        }
        dashboard.setPurchasedPlans(purchasedPlans);
        
        // Recent claims
        List<com.sarvabites.entity.ClaimRequest> claims = claimRequestRepository.findByUserIdOrderByRequestDateDesc(userId);
        dashboard.setRecentClaims(claims.stream()
                .limit(5)
                .map(this::convertToClaimRequestDTO)
                .collect(Collectors.toList()));
        
        // Recent transactions
        List<WalletTransaction> transactions = transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
        dashboard.setRecentTransactions(transactions.stream()
                .limit(5)
                .map(this::convertToTransactionDTO)
                .collect(Collectors.toList()));
        
        // Available locations
        dashboard.setAvailableLocations(AVAILABLE_LOCATIONS);
        
        return dashboard;
    }

    @Transactional
    public Map<String, String> linkApp(Long userId, LinkAppRequest request) {
        Map<String, String> response = new HashMap<>();
        
        // Check if app already linked
        Optional<RegisteredApp> existing = registeredAppRepository
                .findByUserIdAndAppName(userId, request.getAppName());
        
        if (existing.isPresent()) {
            response.put("status", "error");
            response.put("message", "App already linked. Status: " + existing.get().getStatus());
            return response;
        }
        
        // Create new app link request
        RegisteredApp app = new RegisteredApp();
        app.setUserId(userId);
        app.setAppName(request.getAppName());
        app.setRegisteredId(request.getRegisteredId());
        app.setStatus("PENDING");
        app.setLinkedDate(LocalDateTime.now());
        
        registeredAppRepository.save(app);
        
        response.put("status", "success");
        response.put("message", "App link request submitted. Waiting for admin approval.");
        return response;
    }

    @Transactional
    public Map<String, String> submitClaimRequest(Long userId, com.sarvabites.dto.ClaimRequestDTO request) {
        Map<String, String> response = new HashMap<>();
        
        // Check if user can claim today
        Map<String, Boolean> canClaim = canClaimToday(userId);
        if (!canClaim.get("canClaim")) {
            response.put("status", "error");
            response.put("message", "You have already submitted a claim today. Please try again tomorrow.");
            return response;
        }
        
        // Check if app is linked and verified
        Optional<RegisteredApp> app = registeredAppRepository
                .findByUserIdAndAppNameAndStatus(userId, request.getAppName(), "VERIFIED");
        
        if (app.isEmpty()) {
            response.put("status", "error");
            response.put("message", "App is not verified. Please link and verify the app first.");
            return response;
        }
        
        // Create claim request
        com.sarvabites.entity.ClaimRequest claim = new com.sarvabites.entity.ClaimRequest();
        claim.setUserId(userId);
        claim.setAppName(request.getAppName());
        claim.setLocation(request.getLocation());
        claim.setComplaintType(request.getComplaintType());
        claim.setStatus("PENDING");
        claim.setClaimAmount(new BigDecimal("500"));
        claim.setRequestDate(LocalDateTime.now());
        claim.setRegisteredAppId(app.get().getId());
        
        claimRequestRepository.save(claim);
        
        // Update user's last claim date
        User user = userRepository.findById(userId).get();
        user.setLastClaimDate(LocalDateTime.now());
        user.incrementClaimsSubmitted();
        userRepository.save(user);
        
        response.put("status", "success");
        response.put("message", "Claim request submitted successfully. Waiting for admin approval.");
        return response;
    }

    @Transactional
    public Map<String, String> withdrawMoney(Long userId, WithdrawalRequest request) {
        Map<String, String> response = new HashMap<>();
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        BigDecimal currentBalance = user.getWalletBalance() != null ? user.getWalletBalance() : BigDecimal.ZERO;
        
        if (request.getAmount().compareTo(currentBalance) > 0) {
            response.put("status", "error");
            response.put("message", "Insufficient balance");
            return response;
        }
        
        if (request.getAmount().compareTo(BigDecimal.valueOf(100)) < 0) {
            response.put("status", "error");
            response.put("message", "Minimum withdrawal amount is ₹100");
            return response;
        }
        
        // Update user balance
        user.setWalletBalance(currentBalance.subtract(request.getAmount()));
        userRepository.save(user);
        
        // Create transaction record
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setType("DEBIT");
        transaction.setAmount(request.getAmount());
        transaction.setDescription("Withdrawal request - " + request.getAmount());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setBalanceAfterTransaction(user.getWalletBalance());
        
        transactionRepository.save(transaction);
        
        response.put("status", "success");
        response.put("message", "Withdrawal of ₹" + request.getAmount() + " processed successfully");
        return response;
    }

    @Transactional
    public Map<String, String> buyPlan(Long userId, Long planId) {
        Map<String, String> response = new HashMap<>();
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        if (!plan.isActive()) {
            response.put("status", "error");
            response.put("message", "This plan is no longer available");
            return response;
        }
        
        // Check if user already has this plan
        if (user.getSubscriptionPlan() != null && user.getSubscriptionPlan().getId().equals(planId)) {
            response.put("status", "error");
            response.put("message", "You already have this plan");
            return response;
        }
        
        // Buy plan directly and successfully without checking wallet balance
        // Bypass wallet balance check per user request
        
        // Setup subscription
        user.setSubscriptionPlan(plan);
        
        // Set subscription end date based on duration
        LocalDateTime endDate = LocalDateTime.now();
        switch (plan.getDuration()) {
            case "Monthly":
                endDate = endDate.plusMonths(1);
                break;
            case "Quarterly":
                endDate = endDate.plusMonths(3);
                break;
            case "Yearly":
                endDate = endDate.plusYears(1);
                break;
            default:
                endDate = endDate.plusMonths(1);
        }
        user.setSubscriptionEndDate(endDate);
        user.setSubscriptionType(plan.getName());
        
        userRepository.save(user);
        
        // Increment plan popularity
        plan.incrementPopularity();
        planRepository.save(plan);
        
        // Create transaction record
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setType("DEBIT");
        transaction.setAmount(plan.getPrice());
        transaction.setDescription("Purchased " + plan.getName() + " plan");
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setBalanceAfterTransaction(user.getWalletBalance());
        transaction.setReferenceId(planId);
        transaction.setReferenceType("PLAN_PURCHASE");
        
        transactionRepository.save(transaction);
        
        response.put("status", "success");
        response.put("message", plan.getName() + " plan purchased successfully");
        return response;
    }

    public Map<String, Boolean> canClaimToday(Long userId) {
        Map<String, Boolean> response = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        boolean hasClaimToday = claimRequestRepository.existsByUserIdAndRequestDateBetween(
            userId, 
            today.atStartOfDay(), 
            today.plusDays(1).atStartOfDay()
        );
        
        response.put("canClaim", !hasClaimToday);
        return response;
    }

    // Admin methods for processing claims
    @Transactional
    public Map<String, String> approveClaim(Long claimId, Long adminId) {
        Map<String, String> response = new HashMap<>();
        
        com.sarvabites.entity.ClaimRequest claim = claimRequestRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        
        if (!"PENDING".equals(claim.getStatus())) {
            response.put("status", "error");
            response.put("message", "Claim already processed");
            return response;
        }
        
        // Update claim status
        claim.setStatus("APPROVED");
        claim.setProcessedDate(LocalDateTime.now());
        claim.setProcessedBy(adminId);
        claimRequestRepository.save(claim);
        
        // Add money to user's wallet
        User user = userRepository.findById(claim.getUserId()).get();
        user.addToWallet(claim.getClaimAmount());
        user.incrementSuccessfulClaims();
        userRepository.save(user);
        
        // Create transaction record
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(claim.getUserId());
        transaction.setType("CREDIT");
        transaction.setAmount(claim.getClaimAmount());
        transaction.setDescription("Claim approved for " + claim.getComplaintType() + " - " + claim.getAppName());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setReferenceId(claimId);
        transaction.setReferenceType("CLAIM");
        transaction.setBalanceAfterTransaction(user.getWalletBalance());
        
        transactionRepository.save(transaction);
        
        // Update registered app claim count
        if (claim.getRegisteredAppId() != null) {
            Optional<RegisteredApp> app = registeredAppRepository.findById(claim.getRegisteredAppId());
            app.ifPresent(registeredApp -> {
                registeredApp.incrementClaimCount();
                registeredAppRepository.save(registeredApp);
            });
        }
        
        response.put("status", "success");
        response.put("message", "Claim approved and ₹" + claim.getClaimAmount() + " credited to user wallet");
        return response;
    }
    
    @Transactional
    public Map<String, String> rejectClaim(Long claimId, Long adminId, String reason) {
        Map<String, String> response = new HashMap<>();
        
        com.sarvabites.entity.ClaimRequest claim = claimRequestRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        
        if (!"PENDING".equals(claim.getStatus())) {
            response.put("status", "error");
            response.put("message", "Claim already processed");
            return response;
        }
        
        // Update claim status
        claim.setStatus("REJECTED");
        claim.setProcessedDate(LocalDateTime.now());
        claim.setProcessedBy(adminId);
        claim.setRejectionReason(reason);
        claimRequestRepository.save(claim);
        
        response.put("status", "success");
        response.put("message", "Claim rejected: " + reason);
        return response;
    }

    // Conversion methods
    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());
        dto.setVerified(user.isVerified());
        dto.setActive(user.isActive());
        return dto;
    }
    
    private RegisteredAppDTO convertToRegisteredAppDTO(RegisteredApp app) {
        RegisteredAppDTO dto = new RegisteredAppDTO();
        dto.setId(app.getId());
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
    
    private ClaimRequestDTO convertToClaimRequestDTO(com.sarvabites.entity.ClaimRequest claim) {
        ClaimRequestDTO dto = new ClaimRequestDTO();
        dto.setId(claim.getId());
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
    
    private TransactionDTO convertToTransactionDTO(WalletTransaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setType(transaction.getType());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setStatus(transaction.getStatus());
        return dto;
    }
    private PlanDTO convertToSimplePlanDTO(SubscriptionPlan plan) {
        PlanDTO dto = new PlanDTO();
        dto.setId(plan.getId());
        dto.setName(plan.getName());
        dto.setDescription(plan.getDescription());
        dto.setPrice(plan.getPrice());
        dto.setDuration(plan.getDuration());
        dto.setCoverageAmount(plan.getCoverageAmount());
        return dto;
    }
}