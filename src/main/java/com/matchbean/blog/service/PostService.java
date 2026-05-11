package com.matchbean.blog.service;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.UpdatePostRequest;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface PostService {
    Post getPostById(UUID id);
    List<Post> getAllPosts(UUID categoryId, UUID tagId);
    List<Post> getAllDraftsPosts(User user);

    Post createPost(User user, CreatePostRequest createPostRequest);

    /**
     * Update an existing post by ID.
     *
     * @param id                post ID
     * @param updatePostRequest update payload
     * @return updated post entity
     */
    Post updatePost(UUID id, UpdatePostRequest updatePostRequest);

    void deletePost(UUID id);
}
