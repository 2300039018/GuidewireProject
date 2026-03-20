package com.sarvabites.controller;

import com.sarvabites.dto.*;
import com.sarvabites.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/signup")
    public Map<String, String> signup(@RequestBody SignupRequest request) {
        return service.signup(request);
    }

    @PostMapping("/verify")
    public Map<String, String> verify(@RequestBody SignupRequest request,
                                     @RequestParam String otp) {
        return service.verify(request, otp);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        return service.login(request);
    }
}