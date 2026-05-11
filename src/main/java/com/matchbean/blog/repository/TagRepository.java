package com.matchbean.blog.repository;

import com.matchbean.blog.domain.entities.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {
    /**
     * Find all tags with their posts fetched.
     * Uses DISTINCT to avoid duplicate rows from the JOIN.
     */
    @Query("SELECT DISTINCT t FROM Tag t LEFT JOIN FETCH t.posts")
    List<Tag> findAllWithPostCount();

    List<Tag> findByNameIn(Set<String> names);

}
