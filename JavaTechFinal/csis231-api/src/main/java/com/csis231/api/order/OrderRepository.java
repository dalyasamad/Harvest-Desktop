package com.csis231.api.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;


import com.csis231.api.common.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order>findByClientId(Long clientId);
    //extra method, not included in proposal
    List<Order>findByStatus(OrderStatus status);
    
    // Find orders where the quotation was created by a specific supplier
    @Query("SELECT o FROM Order o WHERE o.quotation.createdBy = :supplierUserId")
    List<Order> findByQuotationCreatedBy(@Param("supplierUserId") Long supplierUserId);
    
    // Find orders by quotation ID
    List<Order> findByQuotationId(Long quotationId);
    
    // Find orders by quotation ID and client ID (client-specific)
    List<Order> findByQuotationIdAndClientId(Long quotationId, Long clientId);
}