package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.repository.UserRepository;
import com.matchbean.blog.security.BlogUserDetails;
import com.matchbean.blog.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AuthenticationServiceImplTest {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String TEST_EMAIL = "testuser@blog.com";
    private static final String TEST_PASSWORD = "password123";

    @BeforeEach
    void setUp() {
        userRepository.findByEmail(TEST_EMAIL).orElseGet(() -> {
            User user = User.builder()
                    .name("Test User")
                    .email(TEST_EMAIL)
                    .password(passwordEncoder.encode(TEST_PASSWORD))
                    .build();
            return userRepository.save(user);
        });
    }

    @Test
    void authenticate_WithValidCredentials_ReturnsUserDetails() {
        UserDetails userDetails = authenticationService.authenticate(TEST_EMAIL, TEST_PASSWORD);

        assertNotNull(userDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertInstanceOf(BlogUserDetails.class, userDetails);
    }

    @Test
    void authenticate_WithInvalidPassword_ThrowsBadCredentialsException() {
        assertThrows(BadCredentialsException.class, () ->
                authenticationService.authenticate(TEST_EMAIL, "wrongpassword"));
    }

    @Test
    void authenticate_WithInvalidEmail_ThrowsBadCredentialsException() {
        assertThrows(BadCredentialsException.class, () ->
                authenticationService.authenticate("nonexistent@blog.com", TEST_PASSWORD));
    }

    @Test
    void generateToken_ReturnsNonNullToken() {
        UserDetails userDetails = authenticationService.authenticate(TEST_EMAIL, TEST_PASSWORD);
        String token = authenticationService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateRefreshToken_ReturnsNonNullToken() {
        UserDetails userDetails = authenticationService.authenticate(TEST_EMAIL, TEST_PASSWORD);
        String refreshToken = authenticationService.generateRefreshToken(userDetails);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
    }

    @Test
    void validateToken_WithValidToken_ReturnsUserDetails() {
        UserDetails userDetails = authenticationService.authenticate(TEST_EMAIL, TEST_PASSWORD);
        String token = authenticationService.generateToken(userDetails);

        UserDetails validatedUser = authenticationService.validateToken(token);

        assertNotNull(validatedUser);
        assertEquals(TEST_EMAIL, validatedUser.getUsername());
    }

    @Test
    void validateRefreshToken_WithValidRefreshToken_ReturnsUserDetails() {
        UserDetails userDetails = authenticationService.authenticate(TEST_EMAIL, TEST_PASSWORD);
        String refreshToken = authenticationService.generateRefreshToken(userDetails);

        UserDetails validatedUser = authenticationService.validateRefreshToken(refreshToken);

        assertNotNull(validatedUser);
        assertEquals(TEST_EMAIL, validatedUser.getUsername());
    }

    @Test
    void validateToken_WithInvalidToken_ThrowsException() {
        assertThrows(Exception.class, () ->
                authenticationService.validateToken("invalid.token.here"));
    }
}
