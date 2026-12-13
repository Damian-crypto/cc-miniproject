package com.miniproject.userservice.controller;

import com.miniproject.userservice.dto.AuthResponse;
import com.miniproject.userservice.dto.LoginRequest;
import com.miniproject.userservice.dto.RegisterRequest;
import com.miniproject.userservice.dto.TokenValidationResponse;
import com.miniproject.userservice.dto.UserProfileResponse;
import com.miniproject.userservice.security.UserPrincipal;
import com.miniproject.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validate(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(authService.validatePrincipal(principal));
    }
}
