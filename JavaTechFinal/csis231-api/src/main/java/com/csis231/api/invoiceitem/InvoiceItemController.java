package com.csis231.api.invoiceitem;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoice-items")
public class InvoiceItemController {

    private final InvoiceItemService invoiceItemService;

    public InvoiceItemController(InvoiceItemService invoiceItemService) {
        this.invoiceItemService = invoiceItemService;
    }

    // Get all items for an invoice
    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<InvoiceItem>> getItemsByInvoice(
            @PathVariable("invoiceId") @NotNull @Positive Long invoiceId
    ) {
        List<InvoiceItem> items = invoiceItemService.getItemsByInvoice(invoiceId);
        return ResponseEntity.ok(items);
    }

    // Create new invoice item
    @PostMapping
    public ResponseEntity<InvoiceItem> createItem(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody InvoiceItem item
    ) {
        InvoiceItem saved = invoiceItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Update existing invoice item
    @PutMapping("/{id}")
    public ResponseEntity<InvoiceItem> updateItem(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody InvoiceItem item
    ) {
        item.setId(id);
        InvoiceItem saved = invoiceItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Delete invoice item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        invoiceItemService.deleteItem(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Get product revenue statistics for 3D visualization (supplier-specific)
    @GetMapping("/revenue-stats")
    public ResponseEntity<List<ProductRevenueDTO>> getProductRevenueStats(
            @RequestParam("supplierUserId") @NotNull @Positive Long supplierUserId) {
        List<ProductRevenueDTO> stats = invoiceItemService.getProductRevenueStatsBySupplier(supplierUserId);
        return ResponseEntity.ok(stats);
    }
}