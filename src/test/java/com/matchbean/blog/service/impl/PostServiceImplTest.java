package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.UpdatePostRequest;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.repository.CategoryRepository;
import com.matchbean.blog.repository.PostRepository;
import com.matchbean.blog.repository.TagRepository;
import com.matchbean.blog.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PostServiceImplTest {

    @Autowired
    private PostServiceImpl postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private Category testCategory;
    private Tag testTag;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(User.builder()
                .name("Post Author")
                .email("postauthor@blog.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        testCategory = categoryRepository.save(Category.builder()
                .name("Tech")
                .posts(new java.util.ArrayList<>())
                .build());

        testTag = tagRepository.save(Tag.builder()
                .name("Java")
                .posts(new HashSet<>())
                .build());
    }

    @Test
    void createPost_WithValidData_ReturnsSavedPost() {
        CreatePostRequest request = CreatePostRequest.builder()
                .title("Test Post Title")
                .content("This is the content of the test post that should be long enough.")
                .status(PostStatus.PUBLISHED)
                .categoryId(testCategory.getId())
                .tagIds(Set.of(testTag.getId()))
                .build();

        Post createdPost = postService.createPost(testUser, request);

        assertNotNull(createdPost);
        assertNotNull(createdPost.getId());
        assertEquals("Test Post Title", createdPost.getTitle());
        assertEquals(PostStatus.PUBLISHED, createdPost.getStatus());
        assertEquals(testUser.getId(), createdPost.getAuthor().getId());
        assertEquals(testCategory.getId(), createdPost.getCategory().getId());
        assertNotNull(createdPost.getReadingTime());
    }

    @Test
    void createPost_WithDraftStatus_SavesAsDraft() {
        CreatePostRequest request = CreatePostRequest.builder()
                .title("Draft Post")
                .content("Draft content with enough text to pass validation.")
                .status(PostStatus.DRAFT)
                .categoryId(testCategory.getId())
                .tagIds(new HashSet<>())
                .build();

        Post createdPost = postService.createPost(testUser, request);

        assertEquals(PostStatus.DRAFT, createdPost.getStatus());
    }

    @Test
    void getPostById_WithExistingId_ReturnsPost() {
        Post savedPost = createAndSavePost("Get By Id Post", PostStatus.PUBLISHED);

        Post foundPost = postService.getPostById(savedPost.getId());

        assertNotNull(foundPost);
        assertEquals("Get By Id Post", foundPost.getTitle());
    }

    @Test
    void getPostById_WithNonExistingId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () ->
                postService.getPostById(UUID.randomUUID()));
    }

    @Test
    void getAllPosts_ReturnsOnlyPublishedPosts() {
        createAndSavePost("Published Post", PostStatus.PUBLISHED);
        createAndSavePost("Draft Post", PostStatus.DRAFT);

        List<Post> allPosts = postService.getAllPosts(null, null);

        assertEquals(1, allPosts.size());
        assertEquals("Published Post", allPosts.get(0).getTitle());
    }

    @Test
    void getAllPosts_FilterByCategory_ReturnsFilteredPosts() {
        Category otherCategory = categoryRepository.save(Category.builder()
                .name("Other")
                .posts(new java.util.ArrayList<>())
                .build());

        Post postInCategory = createAndSavePost("In Category", PostStatus.PUBLISHED, testCategory);
        Post postInOther = createAndSavePostWithCategory("In Other", PostStatus.PUBLISHED, otherCategory);

        List<Post> filtered = postService.getAllPosts(testCategory.getId(), null);

        assertEquals(1, filtered.size());
        assertEquals("In Category", filtered.get(0).getTitle());
    }

    @Test
    void getAllDraftsPosts_ReturnsOnlyUserDrafts() {
        createAndSavePost("Draft 1", PostStatus.DRAFT);
        createAndSavePost("Published 1", PostStatus.PUBLISHED);

        List<Post> drafts = postService.getAllDraftsPosts(testUser);

        assertEquals(1, drafts.size());
        assertEquals("Draft 1", drafts.get(0).getTitle());
    }

    @Test
    void updatePost_WithValidData_UpdatesAndReturnsPost() {
        Post savedPost = createAndSavePost("Original Title", PostStatus.PUBLISHED);

        UpdatePostRequest updateRequest = UpdatePostRequest.builder()
                .id(savedPost.getId())
                .title("Updated Title")
                .content("Updated content that should also be long enough to pass validation rules.")
                .status(PostStatus.DRAFT)
                .categoryId(testCategory.getId())
                .tagIds(new HashSet<>())
                .build();

        Post updatedPost = postService.updatePost(savedPost.getId(), updateRequest);

        assertEquals("Updated Title", updatedPost.getTitle());
        assertEquals(PostStatus.DRAFT, updatedPost.getStatus());
    }

    @Test
    void updatePost_WithChangedCategory_UpdatesCategory() {
        Post savedPost = createAndSavePost("Post With Category", PostStatus.PUBLISHED);

        Category newCategory = categoryRepository.save(Category.builder()
                .name("New Category")
                .posts(new java.util.ArrayList<>())
                .build());

        UpdatePostRequest updateRequest = UpdatePostRequest.builder()
                .id(savedPost.getId())
                .title("Updated Title")
                .content("Content that should be long enough for validation checks to pass.")
                .status(PostStatus.PUBLISHED)
                .categoryId(newCategory.getId())
                .tagIds(new HashSet<>())
                .build();

        Post updatedPost = postService.updatePost(savedPost.getId(), updateRequest);

        assertEquals(newCategory.getId(), updatedPost.getCategory().getId());
    }

    @Test
    void deletePost_WithExistingId_DeletesSuccessfully() {
        Post savedPost = createAndSavePost("To Be Deleted", PostStatus.PUBLISHED);

        postService.deletePost(savedPost.getId());

        assertFalse(postRepository.findById(savedPost.getId()).isPresent());
    }

    @Test
    void deletePost_WithNonExistingId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () ->
                postService.deletePost(UUID.randomUUID()));
    }

    private Post createAndSavePost(String title, PostStatus status) {
        return createAndSavePost(title, status, testCategory);
    }

    private Post createAndSavePost(String title, PostStatus status, Category category) {
        Post post = Post.builder()
                .title(title)
                .content("Content for " + title + " that should be long enough to pass validation.")
                .status(status)
                .readingTime(1)
                .author(testUser)
                .category(category)
                .tags(new HashSet<>())
                .build();
        return postRepository.save(post);
    }

    private Post createAndSavePostWithCategory(String title, PostStatus status, Category category) {
        return createAndSavePost(title, status, category);
    }
}
