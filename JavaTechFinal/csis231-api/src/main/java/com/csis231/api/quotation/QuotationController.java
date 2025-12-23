package com.csis231.api.quotation;

import com.csis231.api.common.QuotationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/quotations")
public class QuotationController {

    private final QuotationService quotationService;

    public QuotationController(QuotationService quotationService) {
        this.quotationService = quotationService;
    }

    // Get all quotations
    @GetMapping
    public ResponseEntity<List<Quotation>> getAllQuotations() {
        List<Quotation> quotations = quotationService.getAllQuotations();
        return ResponseEntity.ok(quotations);
    }

    // Get quotations for specific client
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Quotation>> getQuotationsByClient(@PathVariable @NotNull @Positive Long clientId) {
        List<Quotation> quotations = quotationService.getQuotationsByClient(clientId);
        return ResponseEntity.ok(quotations);
    }

    // Get quotations created by specific supplier
    @GetMapping("/supplier/{supplierUserId}")
    public ResponseEntity<List<Quotation>> getQuotationsBySupplier(@PathVariable @NotNull @Positive Long supplierUserId) {
        List<Quotation> quotations = quotationService.getQuotationsBySupplier(supplierUserId);
        return ResponseEntity.ok(quotations);
    }
    
    // Get available quotations (non-draft) for clients to view
    @GetMapping("/available")
    public ResponseEntity<List<Quotation>> getAvailableQuotations() {
        List<Quotation> quotations = quotationService.getAvailableQuotations();
        return ResponseEntity.ok(quotations);
    }
    
    // Get available quotations for a specific client (filtered by client ID and valid_until date)
    @GetMapping("/available/client/{clientId}")
    public ResponseEntity<List<Quotation>> getAvailableQuotationsForClient(@PathVariable @NotNull @Positive Long clientId) {
        List<Quotation> quotations = quotationService.getAvailableQuotationsForClient(clientId);
        return ResponseEntity.ok(quotations);
    }
    
    // Get available quotations (non-draft) by specific supplier user ID
    @GetMapping("/available/supplier/{supplierUserId}")
    public ResponseEntity<List<Quotation>> getAvailableQuotationsBySupplier(@PathVariable @NotNull @Positive Long supplierUserId) {
        List<Quotation> quotations = quotationService.getAvailableQuotationsBySupplier(supplierUserId);
        return ResponseEntity.ok(quotations);
    }
    
    // Get available quotations (non-draft) by supplier ID
    @GetMapping("/available/by-supplier/{supplierId}")
    public ResponseEntity<List<Quotation>> getAvailableQuotationsBySupplierId(@PathVariable @NotNull @Positive Long supplierId) {
        List<Quotation> quotations = quotationService.getAvailableQuotationsBySupplierId(supplierId);
        return ResponseEntity.ok(quotations);
    }

    // Get quotation by ID
    @GetMapping("/{id}")
    public ResponseEntity<Quotation> getQuotationById(@PathVariable @NotNull @Positive Long id) {
        Quotation quotation = quotationService.getQuotationById(id);
        return ResponseEntity.ok(quotation);
    }

    // Create new quotation
    @PostMapping
    public ResponseEntity<Quotation> createQuotation(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Quotation quotation
    ) {
        Quotation saved = quotationService.saveQuotation(currentUserId, quotation);
        return ResponseEntity.ok(saved);
    }

    // Update existing quotation
    @PutMapping("/{id}")
    public ResponseEntity<Quotation> updateQuotation(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Quotation quotation
    ) {
        quotation.setId(id);
        Quotation saved = quotationService.saveQuotation(currentUserId, quotation);
        return ResponseEntity.ok(saved);
    }

    // Update quotation status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<Quotation> updateQuotationStatus(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody StatusUpdateRequest req
    ) {
        Quotation updated = quotationService.updateQuotationStatus(currentUserId, id, req.getStatus());
        return ResponseEntity.ok(updated);
    }

    // Delete quotation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuotation(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        quotationService.deleteQuotation(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Request model for status updates
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private QuotationStatus status;
        public QuotationStatus getStatus() { return status; }
        public void setStatus(QuotationStatus status) { this.status = status; }
    }
}