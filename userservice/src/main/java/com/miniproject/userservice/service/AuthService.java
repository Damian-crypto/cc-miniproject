package com.miniproject.userservice.service;

import com.miniproject.userservice.dto.AuthResponse;
import com.miniproject.userservice.dto.LoginRequest;
import com.miniproject.userservice.dto.RegisterRequest;
import com.miniproject.userservice.dto.TokenValidationResponse;
import com.miniproject.userservice.dto.UserProfileResponse;
import com.miniproject.userservice.exception.ResourceAlreadyExistsException;
import com.miniproject.userservice.exception.ResourceNotFoundException;
import com.miniproject.userservice.model.Role;
import com.miniproject.userservice.model.User;
import com.miniproject.userservice.repository.UserRepository;
import com.miniproject.userservice.security.JwtService;
import com.miniproject.userservice.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        String normalizedUsername = request.username().trim();

        validateUniqueness(normalizedEmail, normalizedUsername);

        User user = User.builder()
                .username(normalizedUsername)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ROLE_CUSTOMER)
                .build();

        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(user);
        return AuthResponse.bearer(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public TokenValidationResponse validatePrincipal(UserPrincipal principal) {
        return new TokenValidationResponse(principal.getId(), principal.getRole());
    }

    private void validateUniqueness(String email, String username) {
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("Email is already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ResourceAlreadyExistsException("Username is already taken");
        }
    }
}
