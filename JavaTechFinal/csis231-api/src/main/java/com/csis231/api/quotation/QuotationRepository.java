package com.csis231.api.quotation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.csis231.api.common.QuotationStatus;
import java.time.LocalDate;
import java.util.List;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {
    List<Quotation>findByStatus(QuotationStatus status);
    List<Quotation>findByClientId(Long clientId);
    List<Quotation>findByCreatedBy(Long createdBy);
    
    // Get available quotations (non-draft, for clients to view)
    List<Quotation> findByStatusNot(QuotationStatus status);
    
    // Get all available quotations (non-draft, valid_until >= current date)
    @Query("SELECT q FROM Quotation q WHERE q.status != :draftStatus AND q.validUntil >= :currentDate")
    List<Quotation> findAvailableQuotations(
        @Param("draftStatus") QuotationStatus draftStatus,
        @Param("currentDate") LocalDate currentDate
    );
    
    // Get available quotations by supplier (non-draft)
    List<Quotation> findByCreatedByAndStatusNot(Long createdBy, QuotationStatus status);
    
    // Get available quotations for a specific client:
    // - Quotations assigned to this client (client_id = clientId)
    // - OR general quotations (client_id IS NULL)
    // - Status is not DRAFT
    // - valid_until >= current date
    @Query("SELECT q FROM Quotation q WHERE " +
           "q.status != :draftStatus AND " +
           "q.validUntil >= :currentDate AND " +
           "(q.client.id = :clientId OR q.client IS NULL)")
    List<Quotation> findAvailableQuotationsForClient(
        @Param("clientId") Long clientId,
        @Param("draftStatus") QuotationStatus draftStatus,
        @Param("currentDate") LocalDate currentDate
    );
}