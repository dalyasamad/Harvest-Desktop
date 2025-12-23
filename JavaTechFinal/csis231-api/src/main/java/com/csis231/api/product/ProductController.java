package com.csis231.api.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get active products only
    @GetMapping("/active")
    public ResponseEntity<List<Product>> getActiveProducts() {
        List<Product> products = productService.getActiveProducts();
        return ResponseEntity.ok(products);
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
    
    // Get products by supplier ID
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<Product>> getProductsBySupplier(@PathVariable @NotNull @Positive Long supplierId) {
        List<Product> products = productService.getProductsBySupplier(supplierId);
        return ResponseEntity.ok(products);
    }
    
    // Get active products by supplier ID
    @GetMapping("/active/supplier/{supplierId}")
    public ResponseEntity<List<Product>> getActiveProductsBySupplier(@PathVariable @NotNull @Positive Long supplierId) {
        List<Product> products = productService.getActiveProductsBySupplier(supplierId);
        return ResponseEntity.ok(products);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable @NotNull @Positive Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    // Create new product
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Product product
    ) {
        Product saved = productService.saveProduct(currentUserId, product);
        return ResponseEntity.ok(saved);
    }

    // Update existing product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Product product
    ) {
        product.setId(id);
        Product saved = productService.saveProduct(currentUserId, product);
        return ResponseEntity.ok(saved);
    }

    // Update product stock only
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> updateStock(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody StockUpdateRequest req
    ) {
        Product saved = productService.updateStock(currentUserId, id, req.getStockQuantity());
        return ResponseEntity.ok(saved);
    }

    // Update product price only
    @PatchMapping("/{id}/price")
    public ResponseEntity<Product> updatePrice(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody PriceUpdateRequest req
    ) {
        Product saved = productService.updatePrice(currentUserId, id, req.getPrice());
        return ResponseEntity.ok(saved);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        productService.deleteProduct(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Request model for stock updates
    public static class StockUpdateRequest {
        @NotNull
        @Min(value = 0, message = "Stock quantity must be non-negative")
        private Integer stockQuantity;

        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    }

    // Request model for price updates
    public static class PriceUpdateRequest {
        @NotNull
        @Min(value = 0, message = "Price must be non-negative")
        private BigDecimal price;

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
    }
}