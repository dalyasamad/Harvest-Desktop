package com.csis231.api.invoiceitem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
    List<InvoiceItem>findByInvoiceId(Long invoiceId);
    
    @Query("SELECT new com.csis231.api.invoiceitem.ProductRevenueDTO(" +
           "p.id, p.name, " +
           "COALESCE(SUM(ii.lineTotal), 0), " +
           "COALESCE(SUM(ii.qty), 0)) " +
           "FROM InvoiceItem ii " +
           "JOIN ii.product p " +
           "JOIN ii.invoice i " +
           "JOIN i.quotation q " +
           "WHERE q.createdBy = :supplierUserId " +
           "GROUP BY p.id, p.name " +
           "ORDER BY SUM(ii.lineTotal) DESC")
    List<ProductRevenueDTO> getProductRevenueStatsBySupplier(@Param("supplierUserId") Long supplierUserId);
}   