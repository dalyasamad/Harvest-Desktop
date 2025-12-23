package com.csis231.api.orderitem;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.order.Order;
import com.csis231.api.order.OrderService;
import com.csis231.api.product.Product;
import com.csis231.api.product.ProductRepository;
import com.csis231.api.product.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final AuditLogService auditLogService;
    private final ProductRepository productRepository;
    private final OrderService orderService;

    public OrderItemService(OrderItemRepository orderItemRepository, AuditLogService auditLogService, ProductRepository productRepository, OrderService orderService) {
        this.orderItemRepository = orderItemRepository;
        this.auditLogService = auditLogService;
        this.productRepository = productRepository;
        this.orderService = orderService;
    }

    // Get all items for an order
    @Transactional(readOnly = true)
    public List<OrderItem> getItemsByOrder(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    // Create or update order item
    public OrderItem saveItem(Long currentUserId, OrderItem item) {
        boolean isUpdate = item.getId() != null;

        // Validate required fields
        if (item.getOrder() == null || item.getOrder().getId() == null) {
            throw new RuntimeException("order.id is required");
        }
        if (item.getProduct() == null || item.getProduct().getId() == null) {
            throw new RuntimeException("product.id is required");
        }

        // Get related entities
        Long orderId = item.getOrder().getId();
        Order order = orderService.getOrderById(orderId);
        Long productId = item.getProduct().getId();
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));

        item.setOrder(order);
        item.setProduct(product);

        // Calculate item totals
        BigDecimal unitPrice = product.getPrice();
        item.setUnitPrice(unitPrice);

        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQty()));
        item.setLineTotal(lineTotal);

        OrderItem saved = orderItemRepository.save(item);

        // Update order subtotal
        orderService.calculateSubtotal(order);

        // Log audit action
        auditLogService.logAction(currentUserId, "OrderItem", saved.getId(),
                isUpdate ? "UPDATE_ORDER_ITEM" : "CREATE_ORDER_ITEM",
                (isUpdate ? "Updated " : "Created ") + "order item for order " + orderId);

        return saved;
    }

    // Delete order item
    @Transactional
    public void deleteItem(Long currentUserId, Long itemId) {
        OrderItem item = orderItemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Order item not found"));

        auditLogService.logAction(currentUserId, "OrderItem", item.getId(), "DELETE_ORDER_ITEM",
                "Deleted product '" + item.getProduct().getName() + "' from order ID " + item.getOrder().getId());
        orderItemRepository.delete(item);
    }
}