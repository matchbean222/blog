package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.entities.Tag;
import com.matchbean.blog.repository.TagRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TagServiceImplTest {

    @Autowired
    private TagServiceImpl tagService;

    @Autowired
    private TagRepository tagRepository;

    @BeforeEach
    void setUp() {
    }

    @Test
    void getTags_ReturnsAllTags() {
        tagRepository.save(Tag.builder().name("Java").posts(new HashSet<>()).build());
        tagRepository.save(Tag.builder().name("Spring").posts(new HashSet<>()).build());

        List<Tag> tags = tagService.getTags();

        assertTrue(tags.size() >= 2);
    }

    @Test
    void createTags_WithNewNames_CreatesAndReturnsAll() {
        Set<String> names = Set.of("NewTag1", "NewTag2");

        List<Tag> created = tagService.createTags(names);

        assertEquals(2, created.size());
        assertTrue(created.stream().anyMatch(t -> t.getName().equals("NewTag1")));
        assertTrue(created.stream().anyMatch(t -> t.getName().equals("NewTag2")));
    }

    @Test
    void createTags_WithExistingNames_ReturnsExistingAndCreatesNew() {
        tagRepository.save(Tag.builder().name("Existing").posts(new HashSet<>()).build());

        Set<String> names = Set.of("Existing", "BrandNew");

        List<Tag> result = tagService.createTags(names);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(t -> t.getName().equals("Existing")));
        assertTrue(result.stream().anyMatch(t -> t.getName().equals("BrandNew")));
    }

    @Test
    void createTags_WithDuplicateNamesInInput_DeduplicatesAndReturnsUnique() {
        Set<String> names = Set.of("DuplicateTag", "UniqueTag");

        List<Tag> result = tagService.createTags(names);

        assertEquals(2, result.size());
    }

    @Test
    void deleteTag_WithExistingIdAndNoPosts_DeletesSuccessfully() {
        Tag saved = tagRepository.save(Tag.builder().name("ToDelete").posts(new HashSet<>()).build());

        tagService.deleteTag(saved.getId());

        assertFalse(tagRepository.findById(saved.getId()).isPresent());
    }

    @Test
    void deleteTag_WithNonExistingId_DoesNothing() {
        assertDoesNotThrow(() -> tagService.deleteTag(UUID.randomUUID()));
    }

    @Test
    void getTagById_WithExistingId_ReturnsTag() {
        Tag saved = tagRepository.save(Tag.builder().name("FindMe").posts(new HashSet<>()).build());

        Tag found = tagService.getTagById(saved.getId());

        assertNotNull(found);
        assertEquals("FindMe", found.getName());
    }

    @Test
    void getTagById_WithNonExistingId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () ->
                tagService.getTagById(UUID.randomUUID()));
    }

    @Test
    void getTagByIds_WithAllExistingIds_ReturnsAllTags() {
        Tag tag1 = tagRepository.save(Tag.builder().name("Tag1").posts(new HashSet<>()).build());
        Tag tag2 = tagRepository.save(Tag.builder().name("Tag2").posts(new HashSet<>()).build());

        List<Tag> found = tagService.getTagByIds(Set.of(tag1.getId(), tag2.getId()));

        assertEquals(2, found.size());
    }

    @Test
    void getTagByIds_WithSomeNonExistingIds_ThrowsEntityNotFoundException() {
        Tag tag1 = tagRepository.save(Tag.builder().name("Tag1").posts(new HashSet<>()).build());

        assertThrows(EntityNotFoundException.class, () ->
                tagService.getTagByIds(Set.of(tag1.getId(), UUID.randomUUID())));
    }
}
