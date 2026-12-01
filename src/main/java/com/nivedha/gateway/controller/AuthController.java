package com.nivedha.gateway.controller;

import com.nivedha.gateway.service.AuthService;
import com.nivedha.gateway.service.JwtService;
import com.nivedha.gateway.service.TokenBlacklistService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenBlacklistService blacklistService;
    private final JwtService jwtService;

    public record AuthRequest(String username, String password) {}
    public record AuthResponse(String token) {}

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // Keep the token blacklisted only as long as it would still be valid
            long remainingMillis = jwtService.extractExpiration(token).getTime() - System.currentTimeMillis();
            if (remainingMillis > 0) {
                blacklistService.blacklistToken(token, remainingMillis);
            }
        }
        return ResponseEntity.ok("Logged out successfully");
    }
}
