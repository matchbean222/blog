package com.matchbean.blog.service;

import com.matchbean.blog.domain.entities.Tag;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TagService {
    List<Tag> getTags();
    List<Tag> createTags(Set<String> tags);
    void deleteTag(UUID id);
    Tag getTagById(UUID id);
}
