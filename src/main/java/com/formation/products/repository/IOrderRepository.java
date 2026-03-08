package com.formation.products.repository;

import com.formation.products.model.Order;
import com.formation.products.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface IOrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    List<Order> findByCustomerEmail(String email);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findOrdersWithItems();
    void delete(Long id);
}
