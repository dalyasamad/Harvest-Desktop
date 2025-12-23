package com.csis231.api.invoice;

import com.csis231.api.common.InvoiceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    // Get all invoices
    @GetMapping
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        List<Invoice> invoices = invoiceService.getAllInvoices();
        return ResponseEntity.ok(invoices);
    }

    // Get invoice by ID
    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable("id") @NotNull @Positive Long id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(invoice);
    }

    // Get invoices for specific client
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Invoice>> getInvoicesByClient(@PathVariable("clientId") @NotNull @Positive Long clientId) {
        List<Invoice> invoices = invoiceService.getInvoicesByClient(clientId);
        return ResponseEntity.ok(invoices);
    }

    // Get invoices for specific supplier (from quotations created by supplier)
    @GetMapping("/supplier/{supplierUserId}")
    public ResponseEntity<List<Invoice>> getInvoicesBySupplier(@PathVariable("supplierUserId") @NotNull @Positive Long supplierUserId) {
        List<Invoice> invoices = invoiceService.getInvoicesBySupplier(supplierUserId);
        return ResponseEntity.ok(invoices);
    }

    // Create new invoice
    @PostMapping
    public ResponseEntity<Invoice> createInvoice(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Invoice invoice) {
        Invoice saved = invoiceService.saveInvoice(currentUserId, invoice);
        return ResponseEntity.ok(saved);
    }

    // Update existing invoice
    @PutMapping("/{id}")
    public ResponseEntity<Invoice> updateInvoice(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Invoice invoice) {
        invoice.setId(id);
        Invoice saved = invoiceService.saveInvoice(currentUserId, invoice);
        return ResponseEntity.ok(saved);
    }

    // Update invoice status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<Invoice> updateInvoiceStatus(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody StatusUpdateRequest req) {
        Invoice updated = invoiceService.updateInvoiceStatus(currentUserId, id, req.getStatus());
        return ResponseEntity.ok(updated);
    }

    // Delete invoice
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        invoiceService.deleteInvoice(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Request model for status updates
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private InvoiceStatus status;
        public InvoiceStatus getStatus() { return status; }
        public void setStatus(InvoiceStatus status) { this.status = status; }
    }
}