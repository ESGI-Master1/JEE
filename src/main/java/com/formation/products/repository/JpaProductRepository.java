package com.formation.products.repository;

import com.formation.products.dto.CategoryStatsDto;
import com.formation.products.model.Category;
import com.formation.products.model.Product;
import com.formation.products.model.Supplier;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaProductRepository implements IProductRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            em.persist(product);
            return product;
        }
        return em.merge(product);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(em.find(Product.class, id));
    }

    @Override
    public List<Product> findAll() {
        return em.createQuery(
                        "SELECT p FROM Product p JOIN FETCH p.category LEFT JOIN FETCH p.supplier",
                        Product.class)
                .getResultList();
    }

    @Override
    public List<Product> findAllPaged(int page, int size) {
        return em.createQuery(
                        "SELECT p FROM Product p LEFT JOIN FETCH p.category LEFT JOIN FETCH p.supplier ORDER BY p.id",
                        Product.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public List<Product> findByCategory(Category category) {
        return em.createQuery("SELECT p FROM Product p WHERE p.category = :category", Product.class)
                .setParameter("category", category)
                .getResultList();
    }

    @Override
    public List<Product> findBySupplier(Supplier supplier) {
        return em.createQuery("SELECT p FROM Product p WHERE p.supplier = :supplier", Product.class)
                .setParameter("supplier", supplier)
                .getResultList();
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
        return em.createQuery(
                        "SELECT p FROM Product p WHERE p.price BETWEEN :min AND :max ORDER BY p.price",
                        Product.class)
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();
    }

    @Override
    public List<Product> searchByName(String keyword) {
        return em.createQuery("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(:keyword)", Product.class)
                .setParameter("keyword", "%" + keyword + "%")
                .getResultList();
    }

    @Override
    public boolean existsBySku(String sku) {
        Long count = em.createQuery(
                        "SELECT COUNT(p) FROM Product p WHERE p.sku = :sku",
                        Long.class)
                .setParameter("sku", sku)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public List<CategoryStatsDto> getCategoryStats() {
        return em.createQuery(
                        "SELECT new com.formation.products.dto.CategoryStatsDto(" +
                                "COALESCE(c.name, 'Sans categorie'), COUNT(p), AVG(p.price)) " +
                                "FROM Product p LEFT JOIN p.category c " +
                                "GROUP BY c.name " +
                                "ORDER BY c.name",
                        CategoryStatsDto.class)
                .getResultList();
    }

    @Override
    public void delete(Long id) {
        findById(id).ifPresent(product -> em.remove(product));
    }

    @Override
    public long count() {
        return em.createQuery("SELECT COUNT(p) FROM Product p", Long.class).getSingleResult();
    }
}
