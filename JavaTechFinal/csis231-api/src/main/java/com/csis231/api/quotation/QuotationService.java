package com.csis231.api.quotation;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.common.QuotationStatus;
import com.csis231.api.product.ProductService;
import com.csis231.api.quotationitem.QuotationItem;
import com.csis231.api.supplier.Supplier;
import com.csis231.api.supplier.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class QuotationService{
    private final QuotationRepository quotationRepository;
    private final AuditLogService auditLogService;
    private final SupplierRepository supplierRepository;
    private final ProductService productService;

    public QuotationService(QuotationRepository quotationRepository, AuditLogService auditLogService, SupplierRepository supplierRepository, ProductService productService){
        this.quotationRepository = quotationRepository;
        this.auditLogService = auditLogService;
        this.supplierRepository = supplierRepository;
        this.productService = productService;
    }

    // Get all quotations
    @Transactional(readOnly=true)
    public List<Quotation> getAllQuotations(){
        return quotationRepository.findAll();
    }

    // Get quotations for specific client
    @Transactional(readOnly=true)
    public List<Quotation> getQuotationsByClient(Long clientId){
        return quotationRepository.findByClientId(clientId);
    }

    // Get quotations created by specific supplier (user)
    @Transactional(readOnly=true)
    public List<Quotation> getQuotationsBySupplier(Long supplierUserId){
        return quotationRepository.findByCreatedBy(supplierUserId);
    }
    
    // Get available quotations (non-draft) for clients to view and choose
    @Transactional(readOnly=true)
    public List<Quotation> getAvailableQuotations(){
        // Get all non-draft quotations that are still valid (valid_until >= current date)
        // This shows ALL quotations from ALL suppliers, regardless of client assignment
        LocalDate currentDate = LocalDate.now();
        return quotationRepository.findAvailableQuotations(QuotationStatus.DRAFT, currentDate);
    }
    
    // Get available quotations for a specific client:
    // - Quotations assigned to this client OR general quotations (client_id IS NULL)
    // - Status is not DRAFT
    // - valid_until >= current date
    @Transactional(readOnly=true)
    public List<Quotation> getAvailableQuotationsForClient(Long clientId){
        if (clientId == null) {
            throw new RuntimeException("Client ID is required");
        }
        LocalDate currentDate = LocalDate.now();
        return quotationRepository.findAvailableQuotationsForClient(clientId, QuotationStatus.DRAFT, currentDate);
    }
    
    // Get available quotations by supplier (non-draft)
    @Transactional(readOnly=true)
    public List<Quotation> getAvailableQuotationsBySupplier(Long supplierUserId){
        return quotationRepository.findByCreatedByAndStatusNot(supplierUserId, QuotationStatus.DRAFT);
    }
    
    // Get available quotations by supplier ID (looks up supplier, gets user ID, then quotations)
    @Transactional(readOnly=true)
    public List<Quotation> getAvailableQuotationsBySupplierId(Long supplierId){
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        
        // Get user ID from supplier - try createdBy first, then user.getId()
        Long userId = supplier.getCreatedBy();
        if (userId == null && supplier.getUser() != null) {
            userId = supplier.getUser().getId();
        }
        
        if (userId == null) {
            throw new RuntimeException("Supplier user ID not found");
        }
        
        return quotationRepository.findByCreatedByAndStatusNot(userId, QuotationStatus.DRAFT);
    }

    // Get quotation by ID
    @Transactional(readOnly=true)
    public Quotation getQuotationById(Long quotationId){
        return quotationRepository.findById(quotationId).orElseThrow(()->new RuntimeException("Quotation not found"));
    }

    // Create or update quotation
    @Transactional
    public Quotation saveQuotation(Long currentUserId, Quotation quotation){
        boolean isUpdate = quotation.getId() != null;

        // Generate quote number for new quotations
        if(!isUpdate || quotation.getQuoteNumber() == null){
            String quoteNumber = "Q-" + System.currentTimeMillis();
            quotation.setQuoteNumber(quoteNumber);
        }

        // Set creation info for new quotations
        if(!isUpdate) {
            quotation.setCreatedBy(currentUserId);
            quotation.setCreatedAt(java.time.LocalDateTime.now());
        }

        // Set default values
        if(quotation.getValidUntil() == null)
            quotation.setValidUntil(LocalDate.now().plusDays(30));

        // Calculate subtotal
        BigDecimal subtotal = calculateSubtotal(quotation);
        quotation.setSubtotal(subtotal);

        Quotation saved = quotationRepository.save(quotation);

        // Log audit action
        auditLogService.logAction(currentUserId, "Quotation", saved.getId(),
                isUpdate ? "Update_Quotation" : "Create_quotation",
                isUpdate ? ("Updated quotation: " + saved.getId()) : ("Created quotation for: " + saved.getId()));

        return quotationRepository.findById(saved.getId()).orElseThrow(()->new RuntimeException("Quotation not found"));
    }

    // Update quotation status
    @Transactional
    public Quotation updateQuotationStatus(Long currentUserId, Long quotationId, QuotationStatus status){
        Quotation quotation = quotationRepository.findById(quotationId).orElseThrow(()->new RuntimeException("Quotation not found"));
        quotation.setStatus(status);
        Quotation saved = quotationRepository.save(quotation);

        auditLogService.logAction(currentUserId, "Quotation", saved.getId(), "Update status",
                "Changed status to: " + status.name());
        return saved;
    }

    // Delete quotation
    @Transactional
    public void deleteQuotation(Long currentUserId, Long quotationId){
        Quotation quotation = quotationRepository.findById(quotationId).orElseThrow(() -> new RuntimeException("Quotation not found"));

        // Restore stock for all items in the quotation before deleting
        if (quotation.getItems() != null && !quotation.getItems().isEmpty()) {
            for (QuotationItem item : quotation.getItems()) {
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    try {
                        int qty = item.getQty();
                        if (qty > 0) {
                            productService.increaseStock(currentUserId, item.getProduct().getId(), qty);
                        }
                    } catch (Exception e) {
                        // Log error but continue with deletion
                        System.err.println("Error restoring stock for product " + item.getProduct().getId() + ": " + e.getMessage());
                    }
                }
            }
        }

        String clientInfo = quotation.getClient() != null ? " for client id " + quotation.getClient().getId() : " (no client assigned)";
        auditLogService.logAction(currentUserId, "Quotation", quotation.getId(), "Delete quotation",
                "Deleted quotation" + clientInfo);

        quotationRepository.delete(quotation);
    }

    // Calculate quotation subtotal from items
    @Transactional
    public BigDecimal calculateSubtotal(Quotation quotation){
        if(quotation == null){
            return BigDecimal.ZERO;
        }
        
        // For new quotations (no ID), use the items from the quotation object directly
        // For existing quotations, reload from database to ensure items are loaded
        List<com.csis231.api.quotationitem.QuotationItem> items;
        if(quotation.getId() != null) {
            Quotation fullQuotation = quotationRepository.findById(quotation.getId()).orElse(quotation);
            items = fullQuotation.getItems();
        } else {
            items = quotation.getItems();
        }
        
        if(items == null || items.isEmpty()){
            return BigDecimal.ZERO;
        }
        
        // Calculate subtotal, handling null values safely
        return items.stream()
                .filter(item -> item != null && item.getUnitPrice() != null) 
                .map(item -> {
                    try {
                        // getQty() returns int, so if qty field is null, this will throw NPE
                        // We catch it and return ZERO for that item
                        int qty = item.getQty();
                        if (qty <= 0) {
                            return BigDecimal.ZERO;
                        }
                        return item.getUnitPrice().multiply(BigDecimal.valueOf(qty));
                    } catch (NullPointerException | ArithmeticException e) {
                        // qty is null or calculation error
                        return BigDecimal.ZERO;
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Recalculate and update quotation subtotal
    @Transactional
    public void recalculateAndUpdateSubtotal(Long quotationId) {
        Quotation quotation = quotationRepository.findById(quotationId)
            .orElseThrow(() -> new RuntimeException("Quotation not found"));
        BigDecimal newSubtotal = calculateSubtotal(quotation);
        quotation.setSubtotal(newSubtotal);
        quotationRepository.save(quotation);
    }
}