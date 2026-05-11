package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.UpdatePostRequest;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.repository.PostRepository;
import com.matchbean.blog.service.CategoryService;
import com.matchbean.blog.service.PostService;
import com.matchbean.blog.service.TagService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final TagService tagService;
    private final CategoryService categoryService;

    private final static int WORD_PER_MINUTE = 200;

    public PostServiceImpl(PostRepository postRepository, TagService tagService, CategoryService categoryService) {
        this.postRepository = postRepository;
        this.tagService = tagService;
        this.categoryService = categoryService;
    }

    @Override
    public Post getPostById(UUID id) {
        return postRepository.findByIdWithDetails(id).orElseThrow(EntityNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> getAllPosts(UUID categoryId, UUID tagId) {
        if (categoryId != null && tagId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndCategoryAndTagsContaining(
                    PostStatus.PUBLISHED,
                    category,
                    tag
            );
        }
        if (categoryId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            return postRepository.findAllByStatusAndCategory(PostStatus.PUBLISHED, category);
        }
        if (tagId != null) {
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndTagsContaining(PostStatus.PUBLISHED, tag);
        }
        return postRepository.findAllByStatus(PostStatus.PUBLISHED);
    }

    @Override
    public List<Post> getAllDraftsPosts(User user) {
        return postRepository.findAllByAuthorAndStatus(user, PostStatus.DRAFT);
    }

    @Override
    @Transactional
    public Post createPost(User user, CreatePostRequest createPostRequest) {
        Post newPost = new Post();
        newPost.setTitle(createPostRequest.getTitle());
        newPost.setContent(createPostRequest.getContent());
        newPost.setStatus(createPostRequest.getStatus());
        newPost.setAuthor(user);
        newPost.setReadingTime(calculateReadingTime(createPostRequest.getContent()));

        // Look up category by the provided ID; will throw EntityNotFoundException if invalid
        Category category = categoryService.getCategoryById(createPostRequest.getCategoryId());
        newPost.setCategory(category);

        // Look up tags by the provided IDs; will throw EntityNotFoundException if any ID is invalid
        List<Tag> tagByIds = tagService.getTagByIds(createPostRequest.getTagIds());
        newPost.setTags(new HashSet<>(tagByIds));
        return postRepository.save(newPost);
    }

    @Override
    @Transactional
    public Post updatePost(UUID id, UpdatePostRequest updatePostRequest) {
        // Fetch existing post with details; throw if not found
        Post existingPost = postRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Post does not exists with id " + id));
        // Update fields from the request payload
        existingPost.setTitle(updatePostRequest.getTitle());
        existingPost.setContent(updatePostRequest.getContent());
        existingPost.setStatus(updatePostRequest.getStatus());
        existingPost.setReadingTime(calculateReadingTime(updatePostRequest.getContent()));

        // Update category only if the category ID has changed
        if (!existingPost.getCategory().getId().equals(updatePostRequest.getCategoryId())) {
            Category newCategory = categoryService.getCategoryById(updatePostRequest.getCategoryId());
            existingPost.setCategory(newCategory);
        }

        // Update tags only if the tag ID set has changed
        Set<UUID> tagIds = existingPost.getTags().stream().map(Tag::getId).collect(Collectors.toSet());
        Set<UUID> updateTagIds = updatePostRequest.getTagIds();
        if (!tagIds.equals(updateTagIds)) {
            List<Tag> tagByIds = tagService.getTagByIds(updateTagIds);
            existingPost.setTags(new HashSet<>(tagByIds));
        }

        return postRepository.save(existingPost);
    }

    @Override
    public void deletePost(UUID id) {
        // Verify the post exists before deleting; getPostById will throw if not found
        Post post = getPostById(id);
        postRepository.delete(post);
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        int wordCount = content.trim().split("\\s+").length;
        return (int) Math.ceil((double) (wordCount / WORD_PER_MINUTE));
    }
}
