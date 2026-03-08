package com.formation.products.controller;

import com.formation.products.model.Order;
import com.formation.products.model.OrderStatus;
import com.formation.products.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        try {
            Order created = orderService.createOrder(
                    request.getCustomerName(),
                    request.getCustomerEmail(),
                    request.getProductsAndQuantities()
            );
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ProductController.ErrorMessage(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(orderService.getOrder(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ProductController.ErrorMessage(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        try {
            orderService.updateOrderStatus(id, request.getStatus());
            return ResponseEntity.ok(orderService.getOrder(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ProductController.ErrorMessage(e.getMessage()));
        }
    }

    public static class CreateOrderRequest {
        private String customerName;
        private String customerEmail;
        private Map<Long, Integer> productsAndQuantities;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
        }

        public Map<Long, Integer> getProductsAndQuantities() {
            return productsAndQuantities;
        }

        public void setProductsAndQuantities(Map<Long, Integer> productsAndQuantities) {
            this.productsAndQuantities = productsAndQuantities;
        }
    }

    public static class UpdateStatusRequest {
        private OrderStatus status;

        public OrderStatus getStatus() {
            return status;
        }

        public void setStatus(OrderStatus status) {
            this.status = status;
        }
    }
}
