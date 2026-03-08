package com.formation.products.service;

import com.formation.products.exception.ProductNotFoundException;
import com.formation.products.exception.InsufficientStockException;
import com.formation.products.exception.OrderNotFoundException;
import com.formation.products.model.Order;
import com.formation.products.model.OrderItem;
import com.formation.products.model.OrderStatus;
import com.formation.products.model.Product;
import com.formation.products.repository.IOrderRepository;
import com.formation.products.repository.IProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderService {

    private final IOrderRepository orderRepository;
    private final IProductRepository productRepository;

    public OrderService(IOrderRepository orderRepository, IProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Order createOrder(String customerName, String customerEmail, Map<Long, Integer> productsAndQuantities) {
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);

        productsAndQuantities.forEach((productId, quantity) ->
                addOrderItem(order, productId, quantity)
        );

        order.calculateTotal();
        return orderRepository.save(order);
    }

    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.setStatus(newStatus);
        orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findOrdersWithItems();
    }

    private void addOrderItem(Order order, Long productId, Integer quantity) {
        Product product = getProductOrThrow(productId);
        reserveStock(product, quantity);
        order.addItem(buildOrderItem(product, quantity));
    }

    private Product getProductOrThrow(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private void reserveStock(Product product, int quantity) {
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    product.getName(),
                    quantity,
                    product.getStock()
            );
        }
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }

    private OrderItem buildOrderItem(Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        item.preSave();
        return item;
    }
}
