package com.csis231.api.product;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.supplier.Supplier;
import com.csis231.api.supplier.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, AuditLogService auditLogService, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.auditLogService = auditLogService;
        this.supplierRepository = supplierRepository;
    }

    // Get active products only
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        return productRepository.findByIsActiveTrue();
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    // Get products by supplier ID
    @Transactional(readOnly = true)
    public List<Product> getProductsBySupplier(Long supplierId) {
        return productRepository.findBySupplierId(supplierId);
    }
    
    // Get active products by supplier ID
    @Transactional(readOnly = true)
    public List<Product> getActiveProductsBySupplier(Long supplierId) {
        return productRepository.findBySupplierIdAndIsActiveTrue(supplierId);
    }

    // Get product by ID
    @Transactional(readOnly = true)
    public Product getProductById(Long productId) {
        return productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Create or update product
    @Transactional
    public Product saveProduct(Long currentUserId, Product product) {
        boolean isUpdate = (product.getId() != null);
        
        if (isUpdate) {
            // For updates, load existing product to preserve supplier relationship
            Product existingProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Preserve supplier if not provided in update (frontend doesn't send it due to @JsonIgnore)
            if (product.getSupplier() == null && existingProduct.getSupplier() != null) {
                product.setSupplier(existingProduct.getSupplier());
            }
            
            // Preserve createdAt timestamp
            if (product.getCreatedAt() == null && existingProduct.getCreatedAt() != null) {
                product.setCreatedAt(existingProduct.getCreatedAt());
            }
        } else {
            // If creating a new product, automatically set the supplier based on current user
            if (product.getSupplier() == null) {
                Supplier supplier = supplierRepository.findByUserId(currentUserId)
                    .orElseThrow(() -> new RuntimeException("Supplier not found for user ID: " + currentUserId));
                product.setSupplier(supplier);
            }
        }

        Product saved = productRepository.save(product);

        auditLogService.logAction(currentUserId, "Product", saved.getId(),
                isUpdate ? "UPDATE_PRODUCT" : "CREATE_PRODUCT",
                isUpdate ? ("Updated product '" + saved.getName() + "'")
                        : ("Created product '" + saved.getName() + "' at price " + saved.getPrice()));

        return saved;
    }

    // Update product stock quantity (decrease by amount)
    @Transactional
    public Product decreaseStock(Long currentUserId, Long productId, Integer qtyToDecrease) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        
        Integer currentStock = product.getStockQuantity();
        if (currentStock == null) currentStock = 0;
        
        Integer newStock = Math.max(0, currentStock - qtyToDecrease);
        product.setStockQuantity(newStock);
        
        // Auto-deactivate product if stock reaches 0
        if (newStock == 0 && (product.getIsActive() == null || product.getIsActive())) {
            product.setIsActive(false);
        }
        
        Product saved = productRepository.save(product);

        String actionMessage = "Decreased stock of '" + saved.getName() + "' by " + qtyToDecrease + " (from " + currentStock + " to " + newStock + ")";
        if (newStock == 0) {
            actionMessage += ". Product automatically deactivated due to zero stock.";
        }
        
        auditLogService.logAction(currentUserId, "Product", saved.getId(), "DECREASE_STOCK", actionMessage);

        return saved;
    }

    // Increase product stock quantity (restore stock)
    @Transactional
    public Product increaseStock(Long currentUserId, Long productId, Integer qtyToIncrease) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        
        Integer currentStock = product.getStockQuantity();
        if (currentStock == null) currentStock = 0;
        
        Integer newStock = currentStock + qtyToIncrease;
        product.setStockQuantity(newStock);
        
        // Auto-reactivate product if stock is restored above 0 and was previously inactive
        if (newStock > 0 && (product.getIsActive() == null || !product.getIsActive())) {
            product.setIsActive(true);
        }
        
        Product saved = productRepository.save(product);

        String actionMessage = "Increased stock of '" + saved.getName() + "' by " + qtyToIncrease + " (from " + currentStock + " to " + newStock + ")";
        if (newStock > 0 && currentStock == 0 && (saved.getIsActive() != null && saved.getIsActive())) {
            actionMessage += ". Product automatically reactivated due to stock restoration.";
        }
        
        auditLogService.logAction(currentUserId, "Product", saved.getId(), "INCREASE_STOCK", actionMessage);

        return saved;
    }

    // Update product stock quantity
    @Transactional
    public Product updateStock(Long currentUserId, Long productId, Integer newStockQty) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));

        product.setStockQuantity(newStockQty);
        
        // Auto-deactivate product if stock reaches 0
        if (newStockQty == 0 && (product.getIsActive() == null || product.getIsActive())) {
            product.setIsActive(false);
        }
        
        Product saved = productRepository.save(product);

        String actionMessage = "Updated stock of '" + saved.getName() + "' to " + newStockQty;
        if (newStockQty == 0) {
            actionMessage += ". Product automatically deactivated due to zero stock.";
        }
        
        auditLogService.logAction(currentUserId, "Product", saved.getId(), "UPDATE_STOCK", actionMessage);

        return saved;
    }

    // Update product price
    @Transactional
    public Product updatePrice(Long currentUserId, Long productId, BigDecimal newPrice) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setPrice(newPrice);
        Product saved = productRepository.save(product);

        auditLogService.logAction(currentUserId, "Product", saved.getId(), "UPDATE_PRICE",
                "Updated price of '" + saved.getName() + "' to " + newPrice);

        return saved;
    }

    // Delete product
    @Transactional
    public void deleteProduct(Long currentUserId, Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));

        auditLogService.logAction(currentUserId, "Product", product.getId(), "DELETE_PRODUCT",
                "Deleted product '" + product.getName() + "'");

        productRepository.delete(product);
    }
}