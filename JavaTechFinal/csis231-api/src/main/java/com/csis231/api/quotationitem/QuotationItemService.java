package com.csis231.api.quotationitem;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.product.Product;
import com.csis231.api.product.ProductRepository;
import com.csis231.api.product.ProductService;
import com.csis231.api.quotation.Quotation;
import com.csis231.api.quotation.QuotationRepository;
import com.csis231.api.quotation.QuotationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class QuotationItemService {

    private final QuotationItemRepository quotationItemRepository;
    private final AuditLogService auditLogService;
    private final QuotationService quotationService;
    private final ProductRepository productRepository;
    private final QuotationRepository quotationRepository;
    private final ProductService productService;

    public QuotationItemService(QuotationItemRepository quotationItemRepository, AuditLogService auditLogService, QuotationService quotationService, ProductRepository productRepository, QuotationRepository quotationRepository, ProductService productService) {
        this.quotationItemRepository = quotationItemRepository;
        this.auditLogService = auditLogService;
        this.quotationService = quotationService;
        this.productRepository = productRepository;
        this.quotationRepository = quotationRepository;
        this.productService = productService;
    }

    // Get all items for a quotation
    @Transactional(readOnly = true)
    public List<QuotationItem> getItemsByQuotation(Long quotationId) {
        return quotationItemRepository.findByQuotationId(quotationId);
    }

    // Create or update quotation item
    @Transactional
    public QuotationItem saveItem(Long currentUserId, QuotationItem item) {
        boolean isUpdate = item.getId() != null;

        // Validate required fields
        if(item.getQuotation() == null || item.getQuotation().getId() == null)
            throw new RuntimeException("Quotation id is req");
        if(item.getProduct() == null || item.getProduct().getId() == null)
            throw new RuntimeException("Product id is req");

        // Get related entities
        Long quotationId = item.getQuotation().getId();
        Quotation quotation = quotationService.getQuotationById(quotationId);

        Long productId = item.getProduct().getId();
        Product product = productService.getProductById(productId);

        // Validate stock quantity for new items (not updates)
        if (!isUpdate) {
            Integer requestedQty = item.getQty();
            Integer availableStock = product.getStockQuantity();
            
            if (availableStock == null) {
                availableStock = 0;
            }
            
            if (requestedQty == null || requestedQty <= 0) {
                throw new RuntimeException("Invalid quantity: quantity must be greater than 0");
            }
            
            if (requestedQty > availableStock) {
                throw new RuntimeException("Insufficient stock! Available: " + availableStock + ", Requested: " + requestedQty);
            }
        }

        item.setQuotation(quotation);
        item.setProduct(product);

        // Calculate item totals
        BigDecimal unitPrice = product.getPrice();
        item.setUnitPrice(unitPrice);

        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQty()));
        item.setLineTotal(lineTotal);

        QuotationItem saved = quotationItemRepository.save(item);

        // Decrease stock quantity when creating a new quotation item (not on update)
        if (!isUpdate) {
            productService.decreaseStock(currentUserId, productId, item.getQty());
        }

        // Recalculate and update quotation subtotal
        quotationService.recalculateAndUpdateSubtotal(quotationId);

        // Log audit action
        auditLogService.logAction(currentUserId, "QuotationItem", saved.getId(),
                isUpdate ? "UPDATE_QUOTATION_ITEM" : "CREATE_QUOTATION_ITEM",
                isUpdate ? ("Updated quotation item #" + saved.getId())
                        : ("Added product '" + saved.getProduct().getName() + "' to quotation #" + saved.getQuotation().getId()));

        return saved;
    }

    // Delete quotation item
    @Transactional
    public void deleteItem(Long currentUserId, Long itemId) {
        QuotationItem item = quotationItemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Quotation item not found"));
        
        Long quotationId = item.getQuotation() != null ? item.getQuotation().getId() : null;

        auditLogService.logAction(currentUserId, "QuotationItem", item.getId(), "DELETE_QUOTATION_ITEM",
                "Deleted quotation item for product '" + item.getProduct().getName() + "'");

        quotationItemRepository.delete(item);
        
        // Recalculate and update quotation subtotal after deletion
        if (quotationId != null) {
            quotationService.recalculateAndUpdateSubtotal(quotationId);
        }
    }

    // Get all quotation items
    public List<QuotationItem> getAll() {
        return quotationItemRepository.findAll();
    }
}