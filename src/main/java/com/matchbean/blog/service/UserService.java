package com.matchbean.blog.service;

import com.matchbean.blog.domain.entities.User;

import java.util.UUID;

public interface UserService {
    User getUserById(UUID id);
}
