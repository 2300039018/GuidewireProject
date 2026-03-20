package com.sarvabites.service;

import com.sarvabites.dto.*;
import com.sarvabites.entity.User;
import com.sarvabites.repository.UserRepository;
import com.sarvabites.util.PasswordValidator;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private UserRepository repo;
    private OtpService otpService;

    public AuthService(UserRepository repo, OtpService otpService) {
        this.repo = repo;
        this.otpService = otpService;
    }

    // ================= SIGNUP =================
    public Map<String, String> signup(SignupRequest request) {

        Map<String, String> response = new HashMap<>();

        if (repo.findByUsername(request.getUsername()).isPresent()) {
            response.put("status", "error");
            response.put("message", "Username already exists");
            return response;
        }

        if (repo.findByPhone(request.getPhone()).isPresent()) {
            response.put("status", "error");
            response.put("message", "Phone already exists");
            return response;
        }

        if (!request.getPassword().equals(request.getRetypePassword())) {
            response.put("status", "error");
            response.put("message", "Passwords do not match");
            return response;
        }

        if (!PasswordValidator.isValid(request.getPassword())) {
            response.put("status", "error");
            response.put("message", "Weak password");
            return response;
        }

        String otp = otpService.generateOtp(request.getPhone());

        response.put("status", "success");
        response.put("message", "OTP sent");
        response.put("otp", otp); // ⚠️ remove in production

        return response;
    }

    // ================= VERIFY =================
    public Map<String, String> verify(SignupRequest request, String otp) {

        Map<String, String> response = new HashMap<>();

        if (!otpService.verifyOtp(request.getPhone(), otp)) {
            response.put("status", "error");
            response.put("message", "Invalid OTP");
            return response;
        }

        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());
        user.setVerified(true);

        repo.save(user);

        response.put("status", "success");
        response.put("message", "User registered successfully");

        return response;
    }

    // ================= LOGIN =================
    public Map<String, String> login(LoginRequest request) {

        Map<String, String> response = new HashMap<>();

        String input = request.getUsername().trim();

        // 🔴 ADMIN LOGIN (FIXED)
        if (input.equalsIgnoreCase("admin") && request.getPassword().equals("Admin@123")) {
            response.put("status", "success");
            response.put("role", "admin");
            response.put("message", "Admin login successful");
            return response;
        }

        // 🔵 USER LOGIN (USERNAME OR PHONE)
        User user = repo.findByUsername(input)
                .orElse(repo.findByPhone(input).orElse(null));

        if (user == null) {
            response.put("status", "error");
            response.put("message", "User not found");
            return response;
        }

        if (!user.isVerified()) {
            response.put("status", "error");
            response.put("message", "User not verified");
            return response;
        }

        if (!user.getPassword().equals(request.getPassword())) {
            response.put("status", "error");
            response.put("message", "Invalid password");
            return response;
        }

        response.put("status", "success");
        response.put("role", "user");
        response.put("userId", String.valueOf(user.getId()));
        response.put("message", "User login successful");

        return response;
    }
}