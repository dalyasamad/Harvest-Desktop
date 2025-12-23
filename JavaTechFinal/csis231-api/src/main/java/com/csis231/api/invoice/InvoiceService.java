package com.csis231.api.invoice;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.client.Client;
import com.csis231.api.client.ClientRepository;
import com.csis231.api.common.InvoiceStatus;
import com.csis231.api.order.Order;
import com.csis231.api.order.OrderRepository;
import com.csis231.api.quotation.Quotation;
import com.csis231.api.quotation.QuotationRepository;
import jakarta.validation.constraints.Null;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final AuditLogService auditLogService;
    private final QuotationRepository quotationRepository;
    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          AuditLogService auditLogService, QuotationRepository quotationRepository,
                          ClientRepository clientRepository, OrderRepository orderRepository) {
        this.invoiceRepository = invoiceRepository;
        this.auditLogService = auditLogService;
        this.quotationRepository = quotationRepository;
        this.clientRepository = clientRepository;
        this.orderRepository = orderRepository;
    }

    // Get all invoices
    @Transactional(readOnly = true)
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    // Get invoices for specific client
    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByClient(Long clientId) {
        return invoiceRepository.findByClientId(clientId);
    }

    // Get invoices for specific supplier (invoices from quotations created by supplier)
    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesBySupplier(Long supplierUserId) {
        return invoiceRepository.findByQuotationCreatedBy(supplierUserId);
    }

    // Get invoice by ID
    @Transactional(readOnly = true)
    public Invoice getInvoiceById(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }

    // Create or update invoice
    @Transactional
    public Invoice saveInvoice(Long currentUserId, Invoice invoice) {
        boolean isUpdate = invoice.getId() != null;

        // Validate and set related entities
        if(invoice.getClient() != null && invoice.getClient().getId() != null) {
            Client client = clientRepository.findById(invoice.getClient().getId())
                    .orElseThrow(() -> new RuntimeException("Client not found"));
            invoice.setClient(client);
        }

        if(invoice.getQuotation() != null && invoice.getQuotation().getId() != null) {
            Quotation quotation = quotationRepository.findById(invoice.getQuotation().getId())
                    .orElseThrow(() -> new RuntimeException("Quotation not found"));
            invoice.setQuotation(quotation);
        }

        if(invoice.getOrder() != null && invoice.getOrder().getId() != null) {
            Order order = orderRepository.findById(invoice.getOrder().getId())
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            invoice.setOrder(order);
            if (invoice.getClient() == null && order.getClient() != null) {
                invoice.setClient(order.getClient());
            }
        }

        // Set default values for new invoices
        if(!isUpdate) {
            invoice.setCreatedAt(LocalDateTime.now());
        }

        if(invoice.getStatus() == null) {
            invoice.setStatus(InvoiceStatus.PENDING);
        }

        if (invoice.getIssueDate() == null)
            invoice.setIssueDate(LocalDate.now());

        if(invoice.getDueDate() == null)
            invoice.setDueDate(LocalDate.now().plusDays(30));

        if(invoice.getAmountPaid() == null)
            invoice.setAmountPaid(BigDecimal.ZERO);

        // Calculate and set subtotal
        BigDecimal subtotal = calculateSubtotal(invoice);
        invoice.setSubtotal(subtotal);

        Invoice saved = invoiceRepository.save(invoice);

        // Log audit action
        auditLogService.logAction(currentUserId, "Invoice", saved.getId(),
                isUpdate ? "UPDATE_INVOICE" : "CREATE_INVOICE",
                isUpdate ? ("Updated invoice #" + saved.getId())
                        : ("Created new invoice for client ID " + saved.getClient().getId())
        );

        return invoiceRepository.findById(saved.getId())
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }

    // Update invoice status
    @Transactional
    public Invoice updateInvoiceStatus(Long currentUserId, Long invoiceId, InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        invoice.setStatus(status);
        Invoice saved = invoiceRepository.save(invoice);

        auditLogService.logAction(
                currentUserId,
                "Invoice",
                saved.getId(),
                "UPDATE_STATUS",
                "Changed invoice status to " + status.name()
        );

        return saved;
    }

    // Delete invoice
    @Transactional
    public void deleteInvoice(Long currentUserId, Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        auditLogService.logAction(
                currentUserId,
                "Invoice",
                invoice.getId(),
                "DELETE_INVOICE",
                "Deleted invoice for client ID " + invoice.getClient().getId()
        );

        invoiceRepository.delete(invoice);
    }

    // Calculate invoice subtotal from items
    @Transactional
    public BigDecimal calculateSubtotal(Invoice invoice) {
        if(invoice.getItems() == null || invoice.getItems().isEmpty()) {
            invoice.setSubtotal(BigDecimal.ZERO);
            return BigDecimal.ZERO;
        }

        BigDecimal subtotal = invoice.getItems().stream()
                .map(it -> it.getUnitPrice().multiply(BigDecimal.valueOf(it.getQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setSubtotal(subtotal);
        invoiceRepository.save(invoice);
        return subtotal;
    }

    // Create invoice automatically from a confirmed order
    @Transactional
    public Invoice createInvoiceFromOrder(Long currentUserId, Order order) {
        // Check if invoice already exists for this order
        java.util.Optional<Invoice> existingInvoice = invoiceRepository.findByOrderId(order.getId());
        if (existingInvoice.isPresent()) {
            return existingInvoice.get(); // Return existing invoice to avoid duplicates
        }

        // Create new invoice
        Invoice invoice = new Invoice();
        invoice.setClient(order.getClient());
        invoice.setOrder(order);
        invoice.setQuotation(order.getQuotation());
        invoice.setStatus(InvoiceStatus.PENDING);
        invoice.setIssueDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusDays(30));
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setSubtotal(order.getSubtotal() != null ? order.getSubtotal() : BigDecimal.ZERO);
        invoice.setCreatedAt(LocalDateTime.now());

        // Create invoice items from order items
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            java.util.List<com.csis231.api.invoiceitem.InvoiceItem> invoiceItems = new java.util.ArrayList<>();
            for (com.csis231.api.orderitem.OrderItem orderItem : order.getItems()) {
                com.csis231.api.invoiceitem.InvoiceItem invoiceItem = new com.csis231.api.invoiceitem.InvoiceItem();
                invoiceItem.setInvoice(invoice);
                invoiceItem.setProduct(orderItem.getProduct());
                invoiceItem.setDescription(orderItem.getDescription());
                invoiceItem.setQty(orderItem.getQty());
                invoiceItem.setUnitPrice(orderItem.getUnitPrice() != null ? orderItem.getUnitPrice() : BigDecimal.ZERO);
                invoiceItem.setLineTotal(orderItem.getLineTotal() != null ? orderItem.getLineTotal() : BigDecimal.ZERO);
                invoiceItems.add(invoiceItem);
            }
            invoice.setItems(invoiceItems);
        }

        // Save invoice (items will be saved due to cascade)
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        // Recalculate subtotal from items
        calculateSubtotal(savedInvoice);
        
        // Log audit action
        auditLogService.logAction(currentUserId, "Invoice", savedInvoice.getId(), "CREATE_INVOICE",
                "Auto-generated invoice from order #" + order.getId());

        return invoiceRepository.findById(savedInvoice.getId())
                .orElseThrow(() -> new RuntimeException("Invoice not found after creation"));
    }
}