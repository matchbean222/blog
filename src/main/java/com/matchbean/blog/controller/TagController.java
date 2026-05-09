package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.CreateTagRequest;
import com.matchbean.blog.domain.dtos.TagDto;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.mapper.TagMapper;
import com.matchbean.blog.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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
    public ResponseEntity<List<TagDto>>  getAllTags() {
        List<Tag> tags = tagService.getTags();
        List<TagDto> tagRespons = tags.stream().map(tagMapper::toResponse).toList();
        return ResponseEntity.ok(tagRespons);
    }

    @PostMapping
    public ResponseEntity<List<TagDto>> createTags(
            @Valid @RequestBody CreateTagRequest request) {
        List<Tag> saved = tagService.createTags(request.getNames());
        List<TagDto> tagRespons = saved.stream().map(tagMapper::toResponse).toList();
        return new  ResponseEntity<>(tagRespons, HttpStatus.CREATED);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> deleteTags(@PathVariable UUID id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
