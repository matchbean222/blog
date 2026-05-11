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
        return postRepository.findById(id).orElseThrow(EntityNotFoundException::new);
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

    @Override
    @Transactional
    public Post updatePost(UUID id, UpdatePostRequest updatePostRequest) {
        // 还是和之前一样，装傻，， 根据他传进来的东西做判断
        // 为什么，因为 这个 id 是他自己传进的，刚才的 创建是我们自己 在系统里获取的。  呃呃呃呃呃！！！
        Post existingPost = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post does not exists with id " + id));
        // 现在是 已经查询出来了，你传的id对应的 post了。我就装傻 ，你给啥，我就更新啥，我也不去系统获取
        existingPost.setTitle(updatePostRequest.getTitle());
        existingPost.setContent(updatePostRequest.getContent());
        existingPost.setStatus(updatePostRequest.getStatus());
        existingPost.setReadingTime(calculateReadingTime(updatePostRequest.getContent()));

        // 这个 Category  还是根据 你传进来的 Dto 查找  传进的 dto 里面带一个 CategoryId 根据他来查找
        // 预测对了，看用户有没有犯傻，
        if (!existingPost.getCategory().getId().equals(updatePostRequest.getCategoryId())) {
            // 传进来的两个  id ，  updatePostRequest 东西不匹配
            // 说明传进来一个新的 dto 说明 用户把 **分类** 改了
            Category newCategory = categoryService.getCategoryById(updatePostRequest.getCategoryId());
            existingPost.setCategory(newCategory);
        } else {
            // Do nothing
            // 因为你传进的东西没有改，我也就不修改了
        }

        // 逻辑是什么   用户会修改 tag  吗，怎么修改，只有删除和 新增 tag 吧
        // 对一个 集合修改 ，只有 新增 删除
        Set<UUID> tagIds = existingPost.getTags().stream().map(Tag::getId).collect(Collectors.toSet());
        Set<UUID> updateTagIds = updatePostRequest.getTagIds();
        // 集合 可以直接相等吗，equals 方法 重写了？
        if (!tagIds.equals(updateTagIds)) {
            List<Tag> tagByIds = tagService.getTagByIds(updateTagIds);
            existingPost.setTags(new HashSet<>(tagByIds));
        }

        return postRepository.save(existingPost);
    }

    @Override
    public void deletePost(UUID id) {
        // 如果 传的id 所对应的 post 不存在怎么办 我先查查 有没有，
        Post post = getPostById(id);
        // 因为 getPostById()  已经有异常捕获了，不用管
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
