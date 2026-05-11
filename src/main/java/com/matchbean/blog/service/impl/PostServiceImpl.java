package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.repository.PostRepository;
import com.matchbean.blog.service.CategoryService;
import com.matchbean.blog.service.PostService;
import com.matchbean.blog.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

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

        // TODO 根据 传进来的参数查找 category, 而不是自己给他提供 正确的，我要判断的，我装傻
        Category category = categoryService.getCategoryById(createPostRequest.getCategoryId());
        newPost.setCategory(category);

        // TODO 根据传进来的 参数里面带的 好多tagId 来查找 Tag 而不是自己给他提供
        List<Tag> tagByIds = tagService.getTagByIds(createPostRequest.getTagIds());
        newPost.setTags(new HashSet<>(tagByIds));
        return postRepository.save(newPost);
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.isEmpty()) {
            return  0;
        }
        int wordCount = content.trim().split("\\s+").length;
        return (int) Math.ceil((double)(wordCount / WORD_PER_MINUTE));
    }
}
