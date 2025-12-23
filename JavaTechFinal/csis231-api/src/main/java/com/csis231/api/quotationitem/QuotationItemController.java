package com.csis231.api.quotationitem;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/quotation-items")
public class QuotationItemController {

    private final QuotationItemService quotationItemService;

    public QuotationItemController(QuotationItemService quotationItemService) {
        this.quotationItemService = quotationItemService;
    }

    // Get all items for a quotation
    @GetMapping("/quotation/{quotationId}")
    public ResponseEntity<List<QuotationItem>> getItemsByQuotation(@PathVariable @NotNull @Positive Long quotationId) {
        List<QuotationItem> items = quotationItemService.getItemsByQuotation(quotationId);
        return ResponseEntity.ok(items);
    }

    // Create new quotation item
    @PostMapping
    public ResponseEntity<QuotationItem> createItem(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody QuotationItem item) {
        QuotationItem saved = quotationItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Update existing quotation item
    @PutMapping("/{id}")
    public ResponseEntity<QuotationItem> updateItem(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody QuotationItem item) {
        item.setId(id);
        QuotationItem saved = quotationItemService.saveItem(currentUserId, item);
        return ResponseEntity.ok(saved);
    }

    // Delete quotation item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId) {
        quotationItemService.deleteItem(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Get all quotation items
    @GetMapping
    public ResponseEntity<List<QuotationItem>> getAll() {
        return ResponseEntity.ok(quotationItemService.getAll());
    }
}