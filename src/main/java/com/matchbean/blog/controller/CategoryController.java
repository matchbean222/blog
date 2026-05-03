package com.matchbean.blog.controller;

import com.matchbean.blog.domain.dtos.CategoryDto;
import com.matchbean.blog.domain.dtos.CreateCategoryRequest;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.mapper.CategoryMapper;
import com.matchbean.blog.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping(path = "/api/v1/categories")
@ResponseBody
@Controller
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDto>> listCategories() {
        List<Category> categories = categoryService.listCategories();

        List<CategoryDto> dtos = categories.stream().map(categoryMapper::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(
            @RequestBody @Valid CreateCategoryRequest request) {
        Category entity = categoryMapper.toEntity(request);
        System.out.println(entity);
        Category saved = categoryService.createCategory(entity);
        return new  ResponseEntity<>(categoryMapper.toDto(saved), HttpStatus.CREATED);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
