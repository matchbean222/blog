package com.matchbean.blog.controller;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.UpdatePostRequest;
import com.matchbean.blog.domain.dtos.CreatePostRequestDto;
import com.matchbean.blog.domain.dtos.PostDto;
import com.matchbean.blog.domain.dtos.UpdatePostRequestDto;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.mapper.PostMapper;
import com.matchbean.blog.service.PostService;
import com.matchbean.blog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;
    private final UserService userService;

    @Autowired
    public PostController(PostService postService, PostMapper postMapper, UserService userService) {
        this.postService = postService;
        this.postMapper = postMapper;
        this.userService = userService;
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

    @GetMapping("/drafts")
    public ResponseEntity<List<PostDto>> getAllDrafts(@RequestAttribute UUID userId) {
        User logggedUser = userService.getUserById(userId);
        List<Post> draftsPosts = postService.getAllDraftsPosts(logggedUser);
        List<PostDto> list = draftsPosts.stream().map(postMapper::toDto).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<PostDto> createPost(
            @Valid @RequestBody CreatePostRequestDto request,
            @RequestAttribute UUID userId) {
        User logggedUser = userService.getUserById(userId);
        CreatePostRequest createPostRequest = postMapper.toCreatePostRequest(request);
        Post createdPost = postService.createPost(logggedUser, createPostRequest);
        PostDto dto = postMapper.toDto(createdPost);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> updatePost(
            @PathVariable UUID id,
            @Valid@RequestBody UpdatePostRequestDto dto
    ) {
        UpdatePostRequest updatePostRequest = postMapper.toUpdatePostRequest(dto);
        Post updatePost = postService.updatePost(id, updatePostRequest);
        PostDto postDto = postMapper.toDto(updatePost);
        // 更新 状态码 是 OK 200
        return new ResponseEntity<>(postDto, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPost(
            @PathVariable UUID id
    ) {
        Post post = postService.getPostById(id);
        PostDto dto = postMapper.toDto(post);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }
}
