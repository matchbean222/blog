package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.repository.CategoryRepository;
import com.matchbean.blog.repository.PostRepository;
import com.matchbean.blog.repository.TagRepository;
import com.matchbean.blog.service.CategoryService;
import com.matchbean.blog.service.PostService;
import com.matchbean.blog.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final TagService tagService;
    private final CategoryService categoryService;

    public PostServiceImpl(PostRepository postRepository, TagService tagService, CategoryService categoryService) {
        this.postRepository = postRepository;
        this.tagService = tagService;
        this.categoryService = categoryService;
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
}
