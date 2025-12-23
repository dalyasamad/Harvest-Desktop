package com.csis231.api.order;

import com.csis231.api.common.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // Get orders for specific client
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Order>> getOrdersByClient(@PathVariable @NotNull @Positive Long clientId) {
        List<Order> orders = orderService.getOrdersByClient(clientId);
        return ResponseEntity.ok(orders);
    }

    // Get orders for specific supplier (from quotations created by supplier)
    @GetMapping("/supplier/{supplierUserId}")
    public ResponseEntity<List<Order>> getOrdersBySupplier(@PathVariable @NotNull @Positive Long supplierUserId) {
        List<Order> orders = orderService.getOrdersBySupplier(supplierUserId);
        return ResponseEntity.ok(orders);
    }

    // Get orders for a specific quotation
    @GetMapping("/quotation/{quotationId}")
    public ResponseEntity<List<Order>> getOrdersByQuotation(@PathVariable @NotNull @Positive Long quotationId) {
        List<Order> orders = orderService.getOrdersByQuotation(quotationId);
        return ResponseEntity.ok(orders);
    }

    // Get orders for a specific quotation and client (client-specific)
    @GetMapping("/quotation/{quotationId}/client")
    public ResponseEntity<List<Order>> getOrdersByQuotationAndClient(
            @PathVariable @NotNull @Positive Long quotationId,
            @RequestParam("userId") @NotNull @Positive Long currentUserId) {
        List<Order> orders = orderService.getOrdersByQuotationAndClientForUser(quotationId, currentUserId);
        return ResponseEntity.ok(orders);
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable @NotNull @Positive Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    // Create new order
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Order order) {
        Order saved = orderService.saveOrder(currentUserId, order);
        return ResponseEntity.ok(saved);
    }

    // Create order from quotation
    @PostMapping("/from-quotation/{quotationId}")
    public ResponseEntity<Order> createOrderFromQuotation(
            @PathVariable @NotNull @Positive Long quotationId,
            @RequestParam("userId") @NotNull @Positive Long currentUserId) {
        Order order = orderService.createOrderFromQuotation(currentUserId, quotationId);
        return ResponseEntity.ok(order);
    }

    // Update existing order
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Order order) {
        order.setId(id);
        Order saved = orderService.saveOrder(currentUserId, order);
        return ResponseEntity.ok(saved);
    }

    // Update order status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody StatusUpdateRequest req) {
        Order updated = orderService.updateOrderStatus(currentUserId, id, req.getStatus());
        return ResponseEntity.ok(updated);
    }

    // Delete order
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId) {
        orderService.deleteOrder(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Request model for status updates
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private OrderStatus status;
        public OrderStatus getStatus() { return status; }
        public void setStatus(OrderStatus status) { this.status = status; }
    }
}