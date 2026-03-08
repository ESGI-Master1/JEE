package com.formation.products.repository;

import com.formation.products.dto.CategoryStatsDto;
import com.formation.products.model.Category;
import com.formation.products.model.Product;
import com.formation.products.model.Supplier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IProductRepository {
    Product save(Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    List<Product> findAllPaged(int page, int size);
    List<Product> findByCategory(Category category);
    List<Product> findBySupplier(Supplier supplier);
    List<Product> findByPriceRange(BigDecimal min, BigDecimal max);
    List<Product> searchByName(String keyword);
    boolean existsBySku(String sku);
    List<CategoryStatsDto> getCategoryStats();
    void delete(Long id);
    long count();
}
