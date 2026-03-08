package com.formation.products.repository;

import com.formation.products.model.Product;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@ApplicationScoped
public class InMemoryProductRepository implements IProductRepository {

    private final ConcurrentHashMap<String, Product> products = new ConcurrentHashMap<>();

    public InMemoryProductRepository() {
        initData();
    }

    private void initData() {
        save(new Product("Smartphone", "Dernier modèle haut de gamme", new BigDecimal("899.99"), "Électronique", 10));
        save(new Product("Ordinateur Portable", "Puissant pour le développement", new BigDecimal("1499.00"), "Électronique", 5));
        save(new Product("Livre", "Apprendre le Java EE", new BigDecimal("35.50"), "Livres", 50));
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId(UUID.randomUUID().toString());
        }
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public List<Product> findByCategory(String category) {
        return products.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String id) {
        products.remove(id);
    }

    @Override
    public boolean exists(String id) {
        return products.containsKey(id);
    }

    @Override
    public long count() {
        return products.size();
    }
}
