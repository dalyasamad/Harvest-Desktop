package com.csis231.api.supplier;

import com.csis231.api.user.User;
import com.csis231.api.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin
public class SupplierController {

    private final SupplierService supplierService;
    private final UserRepository userRepository;
    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierService supplierService, UserRepository userRepository, SupplierRepository supplierRepository) {
        this.supplierService = supplierService;
        this.userRepository = userRepository;
        this.supplierRepository = supplierRepository;
    }

    // Get all active suppliers
    @GetMapping
    public List<Supplier> listActiveSuppliers() {
        return supplierService.getAllActive();
    }

    // Get supplier by ID
    @GetMapping("/{id}")
    public Supplier getSupplier(@PathVariable @NotNull @Positive Long id) {
        return supplierService.getById(id);
    }
    
    // Get supplier by user ID
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<Supplier> getSupplierByUserId(@PathVariable @NotNull @Positive Long userId) {
        Supplier supplier = supplierService.getByUserId(userId);
        if (supplier != null) {
            return ResponseEntity.ok(supplier);
        }
        return ResponseEntity.notFound().build();
    }

    // Create or update supplier
    @PostMapping
    public Supplier createOrUpdateSupplier(
            @Valid @RequestBody Supplier supplier,
            @RequestParam @NotNull @Positive Long userId) {
        return supplierService.saveSupplier(userId, supplier);
    }

    // Delete supplier
    @DeleteMapping("/{id}")
    public void deleteSupplier(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userid") @NotNull @Positive Long currentUserId) {
        supplierService.deleteSupplier(id, currentUserId);
    }
}