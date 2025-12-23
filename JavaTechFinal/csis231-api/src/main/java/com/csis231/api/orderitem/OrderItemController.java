package com.csis231.api.orderitem;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    // Get all items for an order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItem>> getItemsByOrder(
            @PathVariable @NotNull @Positive Long orderId
    ) {
        List<OrderItem> items = orderItemService.getItemsByOrder(orderId);
        return ResponseEntity.ok(items);
    }

    // Create new order item
    @PostMapping
    public ResponseEntity<OrderItem> createItem(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody OrderItem item
    ) {
        OrderItem saved = orderItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Update existing order item
    @PutMapping("/{id}")
    public ResponseEntity<OrderItem> updateItem(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody OrderItem item
    ) {
        item.setId(id);
        OrderItem saved = orderItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Delete order item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        orderItemService.deleteItem(currentUserId, id);
        return ResponseEntity.noContent().build();
    }
}