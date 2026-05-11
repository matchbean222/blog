package com.matchbean.blog.repository;

import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.domain.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    /**
     * Find all published posts with author, category, and tags fetched in a single query
     * to avoid N+1 lazy-loading issues.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.status = :status")
    List<Post> findAllByStatus(PostStatus status);

    /**
     * Find published posts filtered by category with eager fetching.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.status = :status AND p.category = :category")
    List<Post> findAllByStatusAndCategory(PostStatus status, Category category);

    /**
     * Find published posts filtered by tag with eager fetching.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.status = :status AND :tag MEMBER OF p.tags")
    List<Post> findAllByStatusAndTagsContaining(PostStatus status, Tag tag);

    /**
     * Find published posts filtered by both category and tag with eager fetching.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.status = :status AND p.category = :category AND :tag MEMBER OF p.tags")
    List<Post> findAllByStatusAndCategoryAndTagsContaining(PostStatus status, Category category, Tag tag);

    /**
     * Find all draft posts by author with eager fetching.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.author = :author AND p.status = :status")
    List<Post> findAllByAuthorAndStatus(User author, PostStatus status);

    /**
     * Find a single post by ID with eager fetching of associations.
     */
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.id = :id")
    Optional<Post> findByIdWithDetails(UUID id);
}
