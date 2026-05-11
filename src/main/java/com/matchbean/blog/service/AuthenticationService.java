package com.matchbean.blog.service;

import org.springframework.security.core.userdetails.UserDetails;

public interface AuthenticationService {

    /**
     * Authenticate user by email and password credentials.
     *
     * @param email    user email
     * @param password user password
     * @return authenticated UserDetails
     */
    UserDetails authenticate(String email, String password);

    /**
     * Generate JWT access token for an authenticated user.
     *
     * @param userDetails authenticated user details
     * @return signed JWT token
     */
    String generateToken(UserDetails userDetails);

    /**
     * Validate a JWT token and retrieve the associated user.
     *
     * @param token JWT token
     * @return UserDetails extracted from the token
     */
    UserDetails validateToken(String token);

    /**
     * Generate a refresh token for an authenticated user.
     * Refresh tokens have a longer expiry than access tokens.
     *
     * @param userDetails authenticated user details
     * @return signed refresh JWT token
     */
    String generateRefreshToken(UserDetails userDetails);

    /**
     * Validate a refresh token and return the associated user.
     *
     * @param token refresh JWT token
     * @return UserDetails extracted from the refresh token
     */
    UserDetails validateRefreshToken(String token);
}
