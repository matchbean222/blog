package com.matchbean.blog.service.impl;

import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CategoryServiceImplTest {

    @Autowired
    private CategoryServiceImpl categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        // Clean up to avoid interference between tests
    }

    @Test
    void listCategories_ReturnsAllCategories() {
        categoryRepository.save(Category.builder().name("Tech").posts(new ArrayList<>()).build());
        categoryRepository.save(Category.builder().name("Science").posts(new ArrayList<>()).build());

        List<Category> categories = categoryService.listCategories();

        assertTrue(categories.size() >= 2);
    }

    @Test
    void createCategory_WithValidName_SavesAndReturnsCategory() {
        Category category = Category.builder().name("UniqueCategory").posts(new ArrayList<>()).build();

        Category saved = categoryService.createCategory(category);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals("UniqueCategory", saved.getName());
    }

    @Test
    void createCategory_WithDuplicateName_ThrowsIllegalStateException() {
        categoryRepository.save(Category.builder().name("DuplicateCat").posts(new ArrayList<>()).build());

        Category duplicate = Category.builder().name("DuplicateCat").posts(new ArrayList<>()).build();

        assertThrows(IllegalStateException.class, () -> categoryService.createCategory(duplicate));
    }

    @Test
    void createCategory_WithCaseInsensitiveDuplicateName_ThrowsIllegalStateException() {
        categoryRepository.save(Category.builder().name("CaseTest").posts(new ArrayList<>()).build());

        Category duplicate = Category.builder().name("casetest").posts(new ArrayList<>()).build();

        assertThrows(IllegalStateException.class, () -> categoryService.createCategory(duplicate));
    }

    @Test
    void deleteCategory_WithExistingIdAndNoPosts_DeletesSuccessfully() {
        Category saved = categoryRepository.save(Category.builder().name("ToDelete").posts(new ArrayList<>()).build());

        categoryService.deleteCategory(saved.getId());

        assertFalse(categoryRepository.findById(saved.getId()).isPresent());
    }

    @Test
    void deleteCategory_WithNonExistingId_DoesNothing() {
        // Should not throw
        assertDoesNotThrow(() -> categoryService.deleteCategory(UUID.randomUUID()));
    }

    @Test
    void getCategoryById_WithExistingId_ReturnsCategory() {
        Category saved = categoryRepository.save(Category.builder().name("FindMe").posts(new ArrayList<>()).build());

        Category found = categoryService.getCategoryById(saved.getId());

        assertNotNull(found);
        assertEquals("FindMe", found.getName());
    }

    @Test
    void getCategoryById_WithNonExistingId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () ->
                categoryService.getCategoryById(UUID.randomUUID()));
    }
}
