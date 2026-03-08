package com.formation.products.service;

import com.formation.products.dto.CategoryStatsDto;
import com.formation.products.exception.CategoryNotFoundException;
import com.formation.products.exception.DuplicateProductException;
import com.formation.products.exception.InsufficientStockException;
import com.formation.products.exception.ProductNotFoundException;
import com.formation.products.model.Category;
import com.formation.products.model.Product;
import com.formation.products.repository.ICategoryRepository;
import com.formation.products.repository.IProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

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
        ensureSkuIsAvailable(product.getSku());
        return productRepository.save(product);
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsPage(int page, int size) {
        return productRepository.findAllPaged(page, size);
    }

    public List<Product> getProductsByCategoryId(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        return productRepository.findByCategory(category);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = getProduct(id);
        ensureSkuUnchangedOrAvailable(existingProduct, updatedProduct.getSku());
        applyProductUpdates(existingProduct, updatedProduct);
        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        getProduct(id);
        productRepository.delete(id);
    }

    public void updateStock(Long id, int quantity) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
    }

    public Product createProductWithCategory(Product product, String categoryName) {
        Category category = findOrCreateCategory(categoryName);
        product.setCategory(category);
        ensureSkuIsAvailable(product.getSku());
        return productRepository.save(product);
    }

    public void transferProducts(Long fromCategoryId, Long toCategoryId) {
        Category from = categoryRepository.findById(fromCategoryId)
                .orElseThrow(() -> new CategoryNotFoundException(fromCategoryId));
        Category to = categoryRepository.findById(toCategoryId)
                .orElseThrow(() -> new CategoryNotFoundException(toCategoryId));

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
        product.setSku("RLB001");
        product.setDescription("Produit temporaire pour test rollback");
        product.setPrice(BigDecimal.valueOf(1.00));
        product.setStock(1);
        productRepository.save(product);
        throw new RuntimeException("Rollback demo: exception volontaire");
    }

    public void decreaseStock(Long productId, int quantity) {
        Product product = getProduct(productId);

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(product.getName(), quantity, product.getStock());
        }

        product.setStock(product.getStock() - quantity);
    }

    private void ensureSkuIsAvailable(String sku) {
        if (productRepository.existsBySku(sku)) {
            throw new DuplicateProductException(sku);
        }
    }

    private void ensureSkuUnchangedOrAvailable(Product existingProduct, String newSku) {
        if (!Objects.equals(existingProduct.getSku(), newSku)) {
            ensureSkuIsAvailable(newSku);
        }
    }

    private void applyProductUpdates(Product target, Product source) {
        target.setName(source.getName());
        target.setSku(source.getSku());
        target.setDescription(source.getDescription());
        target.setPrice(source.getPrice());
        target.setCategory(source.getCategory());
        target.setSupplier(source.getSupplier());
        target.setStock(source.getStock());
    }

    private Category findOrCreateCategory(String categoryName) {
        return categoryRepository.findByName(categoryName)
                .orElseGet(() -> {
                    Category newCategory = new Category();
                    newCategory.setName(categoryName);
                    return categoryRepository.save(newCategory);
                });
    }
}
