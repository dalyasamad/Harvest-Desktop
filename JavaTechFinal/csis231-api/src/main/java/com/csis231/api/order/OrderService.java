package com.csis231.api.order;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.common.OrderStatus;
import com.csis231.api.orderitem.OrderItem;
import com.csis231.api.product.ProductService;
import com.csis231.api.quotation.Quotation;
import com.csis231.api.quotation.QuotationService;
import com.csis231.api.quotation.acceptance.QuoteAcceptanceService;
import com.csis231.api.quotationitem.QuotationItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;
    private final ProductService productService;
    private final QuotationService quotationService;
    private final QuoteAcceptanceService quoteAcceptanceService;
    private final com.csis231.api.invoice.InvoiceService invoiceService;
    private final com.csis231.api.client.ClientService clientService;
    private final com.csis231.api.user.UserService userService;

    public OrderService(OrderRepository orderRepository, AuditLogService auditLogService, ProductService productService, QuotationService quotationService, QuoteAcceptanceService quoteAcceptanceService, com.csis231.api.invoice.InvoiceService invoiceService, com.csis231.api.client.ClientService clientService, com.csis231.api.user.UserService userService) {
        this.orderRepository = orderRepository;
        this.auditLogService = auditLogService;
        this.productService = productService;
        this.quotationService = quotationService;
        this.quoteAcceptanceService = quoteAcceptanceService;
        this.invoiceService = invoiceService;
        this.clientService = clientService;
        this.userService = userService;
    }

    // Get all orders
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get orders for specific client
    @Transactional(readOnly = true)
    public List<Order> getOrdersByClient(Long clientId) {
        return orderRepository.findByClientId(clientId);
    }

    // Get orders for specific supplier (orders from quotations created by supplier)
    @Transactional(readOnly = true)
    public List<Order> getOrdersBySupplier(Long supplierUserId) {
        return orderRepository.findByQuotationCreatedBy(supplierUserId);
    }

    // Get order by ID
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    // Create or update order
    @Transactional
    public Order saveOrder(Long currentUserId, Order order) {
        boolean isUpdate = order.getId() != null;

        // Set default status if not provided (only for new orders, not updates)
        // For orders created from quotations, status should already be set to PENDING
        if (!isUpdate && order.getStatus() == null) {
            order.setStatus(OrderStatus.PENDING);
        }

        // Calculate and set order subtotal
        BigDecimal subtotal = calculateSubtotal(order);
        order.setSubtotal(subtotal);
        Order saved = orderRepository.save(order);

        // Decrease product stock quantities when order is created (not on update to avoid double-decrementing)
        if (!isUpdate && order.getItems() != null && !order.getItems().isEmpty()) {
            for (com.csis231.api.orderitem.OrderItem item : order.getItems()) {
                if (item.getProduct() != null && item.getProduct().getId() != null && item.getQty() != null) {
                    try {
                        productService.decreaseStock(currentUserId, item.getProduct().getId(), item.getQty());
                    } catch (Exception e) {
                        // Log error but don't fail the order creation
                        System.err.println("Failed to decrease stock for product " + item.getProduct().getId() + ": " + e.getMessage());
                    }
                }
            }
        }

        // Log audit action
        auditLogService.logAction(currentUserId, "Order", saved.getId(),
                isUpdate ? "UPDATE_ORDER" : "CREATE_ORDER",
                isUpdate ? ("Updated order " + saved.getId()) : ("Created order " + saved.getId())
        );
        return orderRepository.findById(saved.getId()).orElseThrow(() -> new RuntimeException("Order not found after save"));
    }

    // Calculate order subtotal from items
    @Transactional
    public BigDecimal calculateSubtotal(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            order.setSubtotal(BigDecimal.ZERO);
            return BigDecimal.ZERO;
        }

        BigDecimal subtotal = order.getItems().stream()
                .map(it -> it.getUnitPrice().multiply(BigDecimal.valueOf(it.getQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubtotal(subtotal);
        orderRepository.save(order);
        return subtotal;
    }

    // Update order status
    @Transactional
    public Order updateOrderStatus(Long currentUserId, Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);

        // Auto-generate invoice when order is confirmed
        if (newStatus == OrderStatus.CONFIRMED && oldStatus != OrderStatus.CONFIRMED) {
            try {
                // Reload order with items to ensure they're available
                Order orderWithItems = orderRepository.findById(orderId)
                        .orElseThrow(() -> new RuntimeException("Order not found"));
                
                // Create invoice automatically
                invoiceService.createInvoiceFromOrder(currentUserId, orderWithItems);
            } catch (Exception e) {
                // Log error but don't fail the status update
                System.err.println("Failed to auto-generate invoice for order " + orderId + ": " + e.getMessage());
            }
        }

        auditLogService.logAction(currentUserId, "Order", saved.getId(), "UPDATE_STATUS",
                "Changed order status to " + newStatus.name());
        return saved;
    }

    // Check if order already exists for a quotation
    @Transactional(readOnly = true)
    public boolean orderExistsForQuotation(Long quotationId) {
        List<Order> existingOrders = orderRepository.findByQuotationId(quotationId);
        return existingOrders != null && !existingOrders.isEmpty();
    }
    
    // Check if order already exists for a quotation AND specific client (client-specific)
    @Transactional(readOnly = true)
    public boolean orderExistsForQuotationAndClient(Long quotationId, Long clientId) {
        List<Order> existingOrders = orderRepository.findByQuotationIdAndClientId(quotationId, clientId);
        return existingOrders != null && !existingOrders.isEmpty();
    }
    
    // Get existing orders for a quotation
    @Transactional(readOnly = true)
    public List<Order> getOrdersByQuotation(Long quotationId) {
        return orderRepository.findByQuotationId(quotationId);
    }
    
    // Get existing orders for a quotation AND specific client (client-specific)
    @Transactional(readOnly = true)
    public List<Order> getOrdersByQuotationAndClient(Long quotationId, Long clientId) {
        return orderRepository.findByQuotationIdAndClientId(quotationId, clientId);
    }
    
    // Get existing orders for a quotation for the current user's client (client-specific)
    @Transactional(readOnly = true)
    public List<Order> getOrdersByQuotationAndClientForUser(Long quotationId, Long currentUserId) {
        // Get client from current user
        com.csis231.api.user.User user = userService.getUserById(currentUserId);
        if (user == null || user.getEmail() == null) {
            throw new RuntimeException("User not found or email is missing");
        }
        
        com.csis231.api.client.Client client = clientService.getClientByEmail(user.getEmail());
        if (client == null || client.getId() == null) {
            throw new RuntimeException("Client profile not found for current user");
        }
        
        return orderRepository.findByQuotationIdAndClientId(quotationId, client.getId());
    }

    // Create order from quotation
    @Transactional
    public Order createOrderFromQuotation(Long currentUserId, Long quotationId) {
        if (quotationId == null) {
            throw new RuntimeException("Quotation ID is required");
        }
        
        // Get full quotation with items
        com.csis231.api.quotation.Quotation quotation = quotationService.getQuotationById(quotationId);
        
        if (quotation == null) {
            throw new RuntimeException("Quotation not found");
        }
        
        // Get client from current user
        com.csis231.api.client.Client client = null;
        try {
            com.csis231.api.user.User user = userService.getUserById(currentUserId);
            if (user != null && user.getEmail() != null) {
                client = clientService.getClientByEmail(user.getEmail());
            } else {
                throw new RuntimeException("Cannot determine client: user not found or email is missing.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Client not found for user. Please ensure the client profile exists: " + e.getMessage());
        }
        
        if (client == null || client.getId() == null) {
            throw new RuntimeException("Client profile not found for current user");
        }
        
        // Validate that the current client has accepted this quotation (client-specific acceptance)
        com.csis231.api.quotation.acceptance.QuoteAcceptance acceptance = 
            quoteAcceptanceService.getAcceptanceForQuotationAndClient(quotationId, client.getId());
        
        if (acceptance == null || !acceptance.isAccepted()) {
            throw new RuntimeException("Only accepted quotations can be converted to orders. Please accept the quotation first.");
        }
        
        // Check if this client has already created an order for this quotation (prevent duplicate orders)
        List<Order> existingOrders = orderRepository.findByQuotationIdAndClientId(quotationId, client.getId());
        if (existingOrders != null && !existingOrders.isEmpty()) {
            throw new RuntimeException("You have already created an order for this quotation. Order #" + existingOrders.get(0).getId());
        }
        
        // Validate quotation is not rejected (globally)
        if (quotation.getStatus() == com.csis231.api.common.QuotationStatus.REJECTED) {
            throw new RuntimeException("Cannot create order from a rejected quotation");
        }
        
        // Validate quotation is still valid (valid_until date hasn't passed)
        if (quotation.getValidUntil() != null && quotation.getValidUntil().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException("Cannot create order from an expired quotation. Valid until: " + quotation.getValidUntil());
        }
        
        Order order = new Order();
        
        // Set client for the order
        order.setClient(client);
        
        order.setQuotation(quotation);
        // Explicitly set status to PENDING - orders must be accepted/rejected by supplier
        order.setStatus(OrderStatus.PENDING);
        
        // Convert quotation items to order items
        if (quotation.getItems() != null && !quotation.getItems().isEmpty()) {
            List<OrderItem> orderItems = new ArrayList<>();
            for (com.csis231.api.quotationitem.QuotationItem qItem : quotation.getItems()) {
                OrderItem oItem = new OrderItem();
                oItem.setOrder(order);
                oItem.setProduct(qItem.getProduct());
                oItem.setDescription(qItem.getProduct() != null ? qItem.getProduct().getDescription() : null);
                oItem.setQty(qItem.getQty());
                oItem.setUnitPrice(qItem.getUnitPrice());
                oItem.setLineTotal(qItem.getLineTotal());
                orderItems.add(oItem);
            }
            order.setItems(orderItems);
        }
        
        return saveOrder(currentUserId, order);
    }

    // Delete order
    @Transactional
    public void deleteOrder(Long currentUserId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        auditLogService.logAction(currentUserId, "Order", order.getId(), "DELETE_ORDER",
                "Deleted order for client " + order.getClient().getId());

        orderRepository.delete(order);
    }
}