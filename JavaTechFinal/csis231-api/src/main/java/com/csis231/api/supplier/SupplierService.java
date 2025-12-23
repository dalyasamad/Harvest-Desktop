package com.csis231.api.supplier;

import com.csis231.api.user.User;
import com.csis231.api.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private UserRepository userRepository;

    public SupplierService(SupplierRepository supplierRepository, UserRepository userRepository) {
        this.supplierRepository = supplierRepository;
        this.userRepository = userRepository;
    }

    // Get all active suppliers
    @Transactional(readOnly = true)
    public List<Supplier> getAllActive() {
        return supplierRepository.findByActiveTrueOrderByNameAsc();
    }

    // Get supplier by ID
    @Transactional(readOnly = true)
    public Supplier getById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
    }
    
    // Get supplier by user ID
    @Transactional(readOnly = true)
    public Supplier getByUserId(Long userId) {
        return supplierRepository.findByUserId(userId)
                .orElse(null);
    }

    // Create or update supplier with user role validation
    @Transactional
    public Supplier saveSupplier(Long currentUserId, Supplier supplier) {
        // Validate user has SUPPLIER role
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isSupplier()) {
            throw new RuntimeException("User must have SUPPLIER role to create or update a supplier");
        }

        // Check if supplier exists for update
        if (supplier.getId() != null) {
            supplier = supplierRepository.findById(supplier.getId())
                    .orElseThrow(() -> new RuntimeException("Supplier not found"));
        }

        // Set supplier details
        supplier.setName(supplier.getName());
        supplier.setEmail(supplier.getEmail());
        supplier.setPhone(supplier.getPhone());
        supplier.setAddress(supplier.getAddress());
        supplier.setUser(user); // Associate with user

        return supplierRepository.save(supplier); // Save or update supplier
    }

    // Soft delete supplier (set inactive)
    @Transactional
    public void deleteSupplier(Long supplierId, Long currentUserId) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        supplier.setActive(false);
        supplier.setUpdatedBy(currentUserId);
        supplier.setUpdatedAt(LocalDateTime.now());
        supplierRepository.save(supplier);
    }
}