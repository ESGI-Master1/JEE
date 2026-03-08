package com.formation.products.controller;

import com.formation.products.model.Order;
import com.formation.products.model.OrderStatus;
import com.formation.products.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
@RequestMapping({"/api/orders", "/api/v1/orders"})
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order created = orderService.createOrder(
                request.customerName(),
                request.customerEmail(),
                request.productsAndQuantities()
        );
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        orderService.updateOrderStatus(id, request.status());
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    public record CreateOrderRequest(
            @NotBlank(message = "Le nom du client est obligatoire")
            @Size(min = 2, max = 100, message = "Le nom du client doit contenir entre 2 et 100 caractères")
            String customerName,
            @NotBlank(message = "L'email du client est obligatoire")
            @Email(message = "L'email du client est invalide")
            String customerEmail,
            @NotEmpty(message = "La commande doit contenir au moins un produit")
            Map<@NotNull Long, @NotNull @Min(1) @Max(1000) Integer> productsAndQuantities
    ) {
    }

    public record UpdateStatusRequest(
            @NotNull(message = "Le statut est obligatoire")
            OrderStatus status
    ) {
    }
}
