package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.repository.TagRepository;
import com.matchbean.blog.service.TagService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;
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

    @Override
    @Transactional
    public void deleteTag(UUID id) {
        tagRepository.findById(id).ifPresent(tag -> {
            if (!tag.getPosts().isEmpty()) {
                throw new IllegalStateException("Cannot delete tag which has posts");
            }
            tagRepository.deleteById(id);
        });
    }

    @Override
    public Tag getTagById(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No tag found with id: " + id));
    }

    @Override
    public List<Tag> getTagByIds(Set<UUID> ids) {

        List<Tag> foundTags = tagRepository.findAllById(ids);
        if (foundTags.size() != ids.size()) {
            // Some tag IDs were not found in the database
            throw new EntityNotFoundException("Not all specified tag IDs exists");
        }
        return foundTags;
    }
}
