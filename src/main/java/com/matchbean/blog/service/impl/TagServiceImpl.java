package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.repository.TagRepository;
import com.matchbean.blog.service.TagService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public List<Tag> getTags() {
        return tagRepository.findAllWithPostCount();
    }

    @Override
    @Transactional
    public List<Tag> createTags(Set<String> tags) {
        List<Tag> existingTags = tagRepository.findByNameIn(tags);
        Set<String> existingNames = existingTags
                .stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());
        List<Tag> leftNewTags = tags.stream()
                .filter(name -> !existingNames.contains(name))
                .map(tagName ->
                        Tag.builder()
                                .name(tagName)
                                .posts(new HashSet<>())
                                .build())
                .toList();
        List<Tag> saved = new ArrayList<>();
        if (!leftNewTags.isEmpty()) {
            saved = tagRepository.saveAll(leftNewTags);
        }
        saved.addAll(existingTags);
        return saved;
    }
}
