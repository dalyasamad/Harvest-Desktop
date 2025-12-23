package com.csis231.api.supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByActiveTrueOrderByNameAsc();
    
    // Find supplier by user ID
    @Query("SELECT s FROM Supplier s WHERE s.user.id = :userId")
    Optional<Supplier> findByUserId(@Param("userId") Long userId);
}
