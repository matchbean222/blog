package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.CreateTagRequest;
import com.matchbean.blog.domain.dtos.TagResponse;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.mapper.TagMapper;
import com.matchbean.blog.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {
    private final TagService tagService;
    private final TagMapper tagMapper;

    public TagController(TagService tagService, TagMapper tagMapper) {
        this.tagService = tagService;
        this.tagMapper = tagMapper;
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>>  getAllTags() {
        List<Tag> tags = tagService.getTags();
        List<TagResponse> tagResponses = tags.stream().map(tagMapper::toResponse).toList();
        return ResponseEntity.ok(tagResponses);
    }

    @PostMapping
    public ResponseEntity<List<TagResponse>> createTags(
            @Valid @RequestBody CreateTagRequest request) {
        List<Tag> saved = tagService.createTags(request.getNames());
        List<TagResponse> tagResponses = saved.stream().map(tagMapper::toResponse).toList();
        return new  ResponseEntity<>(tagResponses, HttpStatus.CREATED);
    }


}
