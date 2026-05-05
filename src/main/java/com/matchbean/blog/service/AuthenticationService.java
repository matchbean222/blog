package com.matchbean.blog.service;

import org.springframework.security.core.userdetails.UserDetails;

public interface AuthenticationService {

    // 这是 第一步，用用户名密码登录 ，看不是被认证了
    UserDetails authenticate(String email, String password);

    // 这是 认证通过了，就 发给他 jwt token
    String generateToken(UserDetails userDetails);

    /**
     * 之前是通过 用户名和密码来得到，现在是通过 <strong>token<strong>
     */
    UserDetails validateToken(String token);
}
