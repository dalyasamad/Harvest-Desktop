package com.csis231.api.invoiceitem;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.invoice.Invoice;
import com.csis231.api.invoice.InvoiceService;
import com.csis231.api.product.Product;
import com.csis231.api.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvoiceItemService {

    private final InvoiceItemRepository invoiceItemRepository;
    private final AuditLogService auditLogService;
    private final InvoiceService invoiceService;
    private final ProductRepository productRepository;

    public InvoiceItemService(InvoiceItemRepository invoiceItemRepository, AuditLogService auditLogService, InvoiceService invoiceService, ProductRepository productRepository) {
        this.invoiceItemRepository = invoiceItemRepository;
        this.auditLogService = auditLogService;
        this.invoiceService = invoiceService;
        this.productRepository = productRepository;
    }

    // Get all items for an invoice
    @Transactional(readOnly = true)
    public List<InvoiceItem> getItemsByInvoice(Long invoiceId) {
        return invoiceItemRepository.findByInvoiceId(invoiceId);
    }

    // Create or update invoice item
    @Transactional
    public InvoiceItem saveItem(Long currentUserId, InvoiceItem item) {
        boolean isUpdate = (item.getId() != null);

        // Validate required fields
        if(item.getInvoice() == null || item.getInvoice().getId() == null) {
            throw new RuntimeException("Invoice id is req");
        }
        if(item.getProduct() == null || item.getProduct().getId() == null) {
            throw new RuntimeException("Product id is req");
        }

        // Get related entities
        Long invoiceId = item.getInvoice().getId();
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        Long productId = item.getProduct().getId();
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("product not found"));

        item.setInvoice(invoice);
        item.setProduct(product);

        // Calculate item totals
        BigDecimal unitPrice = product.getPrice();
        item.setUnitPrice(unitPrice);

        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQty()));
        item.setLineTotal(lineTotal);

        InvoiceItem saved = invoiceItemRepository.save(item);

        // Update invoice subtotal
        invoiceService.calculateSubtotal(invoice);

        // Log audit action
        auditLogService.logAction(currentUserId, "InvoiceItem", saved.getId(),
                isUpdate ? "UPDATE_INVOICE_ITEM" : "CREATE_INVOICE_ITEM",
                isUpdate ? ("Updated item ID " + saved.getId() + " for invoice ID " + saved.getInvoice().getId())
                        : ("Added new item for invoice ID " + saved.getInvoice().getId()));
        return saved;
    }

    // Delete invoice item
    @Transactional
    public void deleteItem(Long currentUserId, Long itemId) {
        InvoiceItem item = invoiceItemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Invoice item not found"));

        auditLogService.logAction(currentUserId, "InvoiceItem", item.getId(), "DELETE_INVOICE_ITEM",
                "Deleted invoice item with product '" + item.getProduct().getName() + "'");
        invoiceItemRepository.delete(item);
    }

    // Get product revenue statistics for a specific supplier
    @Transactional(readOnly = true)
    public List<ProductRevenueDTO> getProductRevenueStatsBySupplier(Long supplierUserId) {
        return invoiceItemRepository.getProductRevenueStatsBySupplier(supplierUserId);
    }
}