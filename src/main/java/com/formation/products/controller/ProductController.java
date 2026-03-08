package com.formation.products.controller;

import com.formation.products.dto.CategoryStatsDto;
import com.formation.products.dto.PageResponseDto;
import com.formation.products.model.Product;
import com.formation.products.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/products", "/api/v1/products"})
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        validatePaginationParams(page, size);

        if (categoryId != null) {
            return ResponseEntity.ok(productService.getProductsByCategoryId(categoryId));
        }

        if (page != null) {
            return ResponseEntity.ok(buildProductsPageResponse(page, size));
        }

        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/stats/categories")
    public ResponseEntity<List<CategoryStatsDto>> getCategoryStats() {
        return ResponseEntity.ok(productService.getCategoryStats());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product created = productService.createProduct(product);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> adjustStock(@PathVariable Long id, @RequestParam(defaultValue = "0") int quantity) {
        if (quantity < 0) {
            productService.decreaseStock(id, Math.abs(quantity));
        } else {
            productService.updateStock(id, quantity);
        }
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/demo/rollback")
    public ResponseEntity<Map<String, Object>> demoRollback() {
        long before = productService.getProductsCount();
        String message;

        try {
            productService.createProductAndFailForRollback();
            message = "Aucune exception levee";
        } catch (RuntimeException e) {
            message = e.getMessage();
        }

        long after = productService.getProductsCount();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("countBefore", before);
        response.put("countAfter", after);
        response.put("rolledBack", before == after);
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

    private void validatePaginationParams(Integer page, Integer size) {
        if ((page == null) != (size == null)) {
            throw new IllegalArgumentException("Les paramètres page et size doivent être fournis ensemble");
        }
        if (page != null && page < 0) {
            throw new IllegalArgumentException("Le paramètre page doit être >= 0");
        }
        if (size != null && size <= 0) {
            throw new IllegalArgumentException("Le paramètre size doit être > 0");
        }
    }

    private PageResponseDto<Product> buildProductsPageResponse(int page, int size) {
        List<Product> content = productService.getProductsPage(page, size);
        long totalElements = productService.getProductsCount();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResponseDto<>(content, page, size, totalElements, totalPages);
    }

}
