package com.matchbean.blog.repository;

import com.matchbean.blog.domain.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Find all categories with their posts fetched.
     * Uses EntityGraph to avoid N+1 when accessing posts for postCount calculation.
     */
    @Query("SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.posts")
    List<Category> findAllWithPostCount();

    boolean existsByNameIgnoreCase(String name);

    Category getCategoryById(UUID id);
}
