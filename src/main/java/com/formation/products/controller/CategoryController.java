package com.formation.products.controller;

import com.formation.products.dto.CategoryProductsCountDto;
import com.formation.products.model.Category;
import com.formation.products.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/categories", "/api/v1/categories"})
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> create(@Valid @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.ok(categoryService.createCategory(request.name(), request.description()));
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAll() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/demo/n-plus-one")
    public ResponseEntity<List<CategoryProductsCountDto>> demoNPlusOne() {
        return ResponseEntity.ok(categoryService.getCategoriesWithNPlusOnePattern());
    }

    @GetMapping("/demo/optimized")
    public ResponseEntity<List<CategoryProductsCountDto>> demoOptimized() {
        return ResponseEntity.ok(categoryService.getCategoriesOptimized());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryWithProducts(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    public record CreateCategoryRequest(
            @NotBlank(message = "Le nom de la catégorie est obligatoire")
            @Size(min = 2, max = 100, message = "Le nom de la catégorie doit contenir entre 2 et 100 caractères")
            String name,
            @Size(max = 500, message = "La description de la catégorie ne doit pas dépasser 500 caractères")
            String description
    ) {
    }
}
