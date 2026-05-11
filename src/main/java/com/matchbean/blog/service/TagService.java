package com.matchbean.blog.service;

import com.matchbean.blog.domain.entities.Tag;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TagService {
    List<Tag> getTags();
    List<Tag> createTags(Set<String> tags);
    void deleteTag(UUID id);
    Tag getTagById(UUID id);

    /**
     * Find tags by a set of IDs. Throws EntityNotFoundException if any ID is not found.
     *
     * @param ids set of tag IDs
     * @return list of found Tag entities
     */
    List<Tag> getTagByIds(Set<UUID> ids );

}
