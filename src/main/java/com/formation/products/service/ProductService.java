package com.formation.products.service;

import com.formation.products.dto.CategoryStatsDto;
import com.formation.products.model.Category;
import com.formation.products.model.Product;
import com.formation.products.repository.ICategoryRepository;
import com.formation.products.repository.IProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final IProductRepository productRepository;
    private final ICategoryRepository categoryRepository;

    public ProductService(IProductRepository productRepository, ICategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Product createProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouve avec l'id : " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByCategoryId(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Categorie non trouvee avec l'id : " + categoryId));
        return productRepository.findByCategory(category);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        validateProduct(updatedProduct);
        Product existingProduct = getProduct(id);
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setSupplier(updatedProduct.getSupplier());
        existingProduct.setStock(updatedProduct.getStock());
        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        productRepository.delete(id);
    }

    public void updateStock(Long id, int quantity) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
    }

    public Product createProductWithCategory(Product product, String categoryName) {
        Category category = categoryRepository.findByName(categoryName)
                .orElseGet(() -> {
                    Category newCategory = new Category();
                    newCategory.setName(categoryName);
                    return categoryRepository.save(newCategory);
                });
        product.setCategory(category);
        validateProduct(product);
        return productRepository.save(product);
    }

    public void transferProducts(Long fromCategoryId, Long toCategoryId) {
        Category from = categoryRepository.findById(fromCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Categorie source non trouvee : " + fromCategoryId));
        Category to = categoryRepository.findById(toCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Categorie destination non trouvee : " + toCategoryId));

        List<Product> products = productRepository.findByCategory(from);
        for (Product product : products) {
            product.setCategory(to);
            productRepository.save(product);
        }
    }

    public List<CategoryStatsDto> getCategoryStats() {
        return productRepository.getCategoryStats();
    }

    public long getProductsCount() {
        return productRepository.count();
    }

    public void createProductAndFailForRollback() {
        Product product = new Product();
        product.setName("ROLLBACK-DEMO");
        product.setDescription("Produit temporaire pour test rollback");
        product.setPrice(BigDecimal.valueOf(1.00));
        product.setStock(1);
        productRepository.save(product);
        throw new RuntimeException("Rollback demo: exception volontaire");
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas etre vide");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le prix doit etre positif");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("Le stock doit etre positif ou nul");
        }
    }
}
