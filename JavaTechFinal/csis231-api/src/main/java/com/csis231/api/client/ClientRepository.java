package com.csis231.api.client;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
    //extra method, not included in proposal
    List<Client> findByNameContaining(String name);
    java.util.Optional<Client> findByEmail(String email);
    
    // Get distinct clients who have orders from quotations created by a specific supplier
    @Query("SELECT DISTINCT o.client FROM Order o WHERE o.quotation.createdBy = :supplierUserId")
    List<Client> findClientsBySupplierUserId(@Param("supplierUserId") Long supplierUserId);
}