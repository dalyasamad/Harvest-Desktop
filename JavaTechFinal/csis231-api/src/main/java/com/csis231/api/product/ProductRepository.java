package com.csis231.api.product;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByIsActiveTrue();
    
    // Find products by supplier
    List<Product> findBySupplierId(Long supplierId);
    
    // Find active products by supplier
    List<Product> findBySupplierIdAndIsActiveTrue(Long supplierId);
}