package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.AuthResponse;
import com.matchbean.blog.domain.dtos.LoginRequest;
import com.matchbean.blog.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/login")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        UserDetails userDetails = authenticationService.authenticate(
                request.getEmail(),
                request.getPassword());
        String token = authenticationService.generateToken(userDetails);
        AuthResponse authResponse = new AuthResponse(token, 86400L);
        return ResponseEntity.ok(authResponse);

    }
}
