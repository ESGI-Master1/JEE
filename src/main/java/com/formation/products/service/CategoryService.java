package com.formation.products.service;

import com.formation.products.dto.CategoryProductsCountDto;
import com.formation.products.exception.CategoryNotEmptyException;
import com.formation.products.exception.CategoryNotFoundException;
import com.formation.products.model.Category;
import com.formation.products.repository.ICategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoryService {

    private final ICategoryRepository categoryRepository;

    public CategoryService(ICategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryWithProducts(Long id) {
        return categoryRepository.findByIdWithProducts(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public void deleteCategory(Long id) {
        Category category = categoryRepository.findByIdWithProducts(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        if (!category.getProducts().isEmpty()) {
            throw new CategoryNotEmptyException("Impossible de supprimer une catégorie contenant des produits");
        }
        categoryRepository.delete(id);
    }

    public List<CategoryProductsCountDto> getCategoriesWithNPlusOnePattern() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(category -> new CategoryProductsCountDto(
                        category.getId(),
                        category.getName(),
                        category.getProducts().size()
                ))
                .collect(Collectors.toList());
    }

    public List<CategoryProductsCountDto> getCategoriesOptimized() {
        List<Category> categories = categoryRepository.findAllWithProducts();
        return categories.stream()
                .map(category -> new CategoryProductsCountDto(
                        category.getId(),
                        category.getName(),
                        category.getProducts().size()
                ))
                .collect(Collectors.toList());
    }
}
