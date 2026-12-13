package com.miniproject.userservice.security;

import com.miniproject.userservice.exception.InvalidTokenException;
import com.miniproject.userservice.model.Role;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Optional<String> tokenOptional = jwtService.extractBearerToken(request.getHeader(HttpHeaders.AUTHORIZATION));

        if (tokenOptional.isPresent() && SecurityContextHolder.getContext().getAuthentication() == null) {
            authenticateToken(tokenOptional.get(), request);
        }

        filterChain.doFilter(request, response);
    }

    private void authenticateToken(String token, HttpServletRequest request) {
        try {
            Claims claims = jwtService.parseClaims(token);
            Long userId = jwtService.extractUserId(claims);
            String email = jwtService.extractEmail(claims);
            Role role = jwtService.extractRole(claims);

            UserPrincipal principal = UserPrincipal.fromClaims(userId, email, role);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (InvalidTokenException ex) {
            SecurityContextHolder.clearContext();
        }
    }
}
