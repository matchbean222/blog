package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.PostDto;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.mapper.PostMapper;
import com.matchbean.blog.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;
    @Autowired
    public PostController(PostService postService, PostMapper postMapper) {
        this.postService = postService;
        this.postMapper = postMapper;
    }

    @GetMapping
    public ResponseEntity<List<PostDto>> getAllPosts(
            @RequestParam(required = false)UUID categoryId,
            @RequestParam(required = false)UUID tagId
            ) {
        List<Post> allPosts = postService.getAllPosts(categoryId, tagId);
        List<PostDto> list = allPosts.stream().map(postMapper::toDto).toList();
        return ResponseEntity.ok(list);
    }
}
