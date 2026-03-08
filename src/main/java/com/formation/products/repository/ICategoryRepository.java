package com.formation.products.repository;

import com.formation.products.model.Category;

import java.util.List;
import java.util.Optional;

public interface ICategoryRepository {
    Category save(Category category);
    Optional<Category> findById(Long id);
    Optional<Category> findByIdWithProducts(Long id);
    List<Category> findAllWithProducts();
    Optional<Category> findByName(String name);
    List<Category> findAll();
    void delete(Long id);
}
