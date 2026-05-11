package com.matchbean.blog.controller;

import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.repository.CategoryRepository;
import com.matchbean.blog.repository.PostRepository;
import com.matchbean.blog.repository.TagRepository;
import com.matchbean.blog.repository.UserRepository;
import com.matchbean.blog.security.BlogUserDetails;
import com.matchbean.blog.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
class PostControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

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

    @Autowired
    private AuthenticationService authenticationService;

    private String accessToken;
    private UUID userId;
    private Category testCategory;
    private Tag testTag;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        User testUser = userRepository.findByEmail("postcontroller@blog.com").orElseGet(() ->
                userRepository.save(User.builder()
                        .name("Post Controller User")
                        .email("postcontroller@blog.com")
                        .password(passwordEncoder.encode("password123"))
                        .build()));

        BlogUserDetails userDetails = new BlogUserDetails(testUser);
        accessToken = authenticationService.generateToken(userDetails);
        userId = testUser.getId();

        testCategory = categoryRepository.save(Category.builder()
                .name("ControllerCat")
                .posts(new ArrayList<>())
                .build());

        testTag = tagRepository.save(Tag.builder()
                .name("ControllerTag")
                .posts(new HashSet<>())
                .build());
    }

    @Test
    void getAllPosts_WithoutAuth_ReturnsPublishedPosts() throws Exception {
        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk());
    }

    @Test
    void createPost_WithValidData_ReturnsCreated() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Test Post Title",
                "content", "This is test content that should be long enough to pass validation requirements.",
                "categoryId", testCategory.getId().toString(),
                "tagIds", List.of(testTag.getId().toString()),
                "status", "PUBLISHED"
        );

        mockMvc.perform(post("/api/v1/posts")
                        .with(csrf())
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Post Title"))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void createPost_WithoutAuth_ReturnsForbidden() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Unauthorized Post",
                "content", "Content for unauthorized post creation attempt.",
                "categoryId", testCategory.getId().toString(),
                "tagIds", List.of(),
                "status", "PUBLISHED"
        );

        mockMvc.perform(post("/api/v1/posts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getPostById_WithExistingId_ReturnsPost() throws Exception {
        // Create a post directly in the repository to avoid CSRF complexity
        Post savedPost = Post.builder()
                .title("Findable Post")
                .content("Content for the post that we will try to find by ID.")
                .status(PostStatus.PUBLISHED)
                .readingTime(1)
                .author(userRepository.findById(userId).orElseThrow())
                .category(testCategory)
                .tags(new HashSet<>())
                .build();
        postRepository.save(savedPost);

        mockMvc.perform(get("/api/v1/posts/" + savedPost.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedPost.getId().toString()));
    }

    @Test
    void getPostById_WithNonExistingId_ReturnsNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/posts/" + randomId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletePost_WithAuth_ReturnsNoContent() throws Exception {
        Post savedPost = Post.builder()
                .title("To Be Deleted")
                .content("Content for the post that will be deleted shortly.")
                .status(PostStatus.PUBLISHED)
                .readingTime(1)
                .author(userRepository.findById(userId).orElseThrow())
                .category(testCategory)
                .tags(new HashSet<>())
                .build();
        postRepository.save(savedPost);

        mockMvc.perform(delete("/api/v1/posts/" + savedPost.getId())
                        .with(csrf())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getDrafts_WithAuth_ReturnsUserDrafts() throws Exception {
        Post draftPost = Post.builder()
                .title("Draft Post")
                .content("Content for the draft post that only the author can see.")
                .status(PostStatus.DRAFT)
                .readingTime(1)
                .author(userRepository.findById(userId).orElseThrow())
                .category(testCategory)
                .tags(new HashSet<>())
                .build();
        postRepository.save(draftPost);

        mockMvc.perform(get("/api/v1/posts/drafts")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
    }
}
