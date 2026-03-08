package com.formation.products.repository;

import com.formation.products.model.Order;
import com.formation.products.model.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaOrderRepository implements IOrderRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            em.persist(order);
            return order;
        }
        return em.merge(order);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(em.find(Order.class, id));
    }

    @Override
    public List<Order> findAll() {
        return em.createQuery("SELECT o FROM PurchaseOrder o", Order.class).getResultList();
    }

    @Override
    public List<Order> findByCustomerEmail(String email) {
        return em.createQuery("SELECT o FROM PurchaseOrder o WHERE o.customerEmail = :email", Order.class)
                .setParameter("email", email)
                .getResultList();
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return em.createQuery("SELECT o FROM PurchaseOrder o WHERE o.status = :status", Order.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Order> findOrdersWithItems() {
        return em.createQuery("SELECT DISTINCT o FROM PurchaseOrder o JOIN FETCH o.items i JOIN FETCH i.product", Order.class)
                .getResultList();
    }

    @Override
    public void delete(Long id) {
        findById(id).ifPresent(order -> em.remove(order));
    }
}
