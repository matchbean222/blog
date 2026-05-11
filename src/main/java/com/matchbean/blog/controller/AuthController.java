package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.AuthResponse;
import com.matchbean.blog.domain.dtos.LoginRequest;
import com.matchbean.blog.domain.dtos.RefreshRequest;
import com.matchbean.blog.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        UserDetails userDetails = authenticationService.authenticate(
                request.getEmail(),
                request.getPassword());
        String accessToken = authenticationService.generateToken(userDetails);
        String refreshToken = authenticationService.generateRefreshToken(userDetails);
        AuthResponse authResponse = AuthResponse.builder()
                .token(accessToken)
                .expiresIn(86400L)
                .refreshToken(refreshToken)
                .refreshExpiresIn(604800L)
                .build();
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        UserDetails userDetails = authenticationService.validateRefreshToken(request.getRefreshToken());
        String newAccessToken = authenticationService.generateToken(userDetails);
        String newRefreshToken = authenticationService.generateRefreshToken(userDetails);
        AuthResponse authResponse = AuthResponse.builder()
                .token(newAccessToken)
                .expiresIn(86400L)
                .refreshToken(newRefreshToken)
                .refreshExpiresIn(604800L)
                .build();
        return ResponseEntity.ok(authResponse);
    }
}
