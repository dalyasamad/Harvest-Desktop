package com.csis231.api.invoice;

import com.csis231.api.common.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByClientId(Long clientId);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findByIssueDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Find invoices where the quotation was created by a specific supplier
    @Query("SELECT i FROM Invoice i WHERE i.quotation.createdBy = :supplierUserId")
    List<Invoice> findByQuotationCreatedBy(@Param("supplierUserId") Long supplierUserId);
    
    // Find invoice by order ID
    @Query("SELECT i FROM Invoice i WHERE i.order.id = :orderId")
    java.util.Optional<Invoice> findByOrderId(@Param("orderId") Long orderId);
}
