package com.formation.products.repository;

import com.formation.products.model.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCategoryRepository implements ICategoryRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            em.persist(category);
            return category;
        }
        return em.merge(category);
    }

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

    @Override
    public Optional<Category> findByIdWithProducts(Long id) {
        List<Category> categories = em.createQuery(
                        "SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.products WHERE c.id = :id",
                        Category.class)
                .setParameter("id", id)
                .getResultList();
        return categories.stream().findFirst();
    }

    @Override
    public Optional<Category> findByName(String name) {
        List<Category> categories = em.createQuery("SELECT c FROM Category c WHERE c.name = :name", Category.class)
                .setParameter("name", name)
                .getResultList();
        return categories.stream().findFirst();
    }

    @Override
    public List<Category> findAllWithProducts() {
        return em.createQuery(
                        "SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.products",
                        Category.class)
                .getResultList();
    }

    @Override
    public List<Category> findAll() {
        return em.createQuery("SELECT c FROM Category c", Category.class).getResultList();
    }

    @Override
    public void delete(Long id) {
        findById(id).ifPresent(category -> em.remove(category));
    }
}
