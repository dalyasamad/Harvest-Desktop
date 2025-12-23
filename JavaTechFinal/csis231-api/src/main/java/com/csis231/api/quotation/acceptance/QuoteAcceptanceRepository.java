package com.csis231.api.quotation.acceptance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
public interface QuoteAcceptanceRepository extends JpaRepository<QuoteAcceptance, Long> {
    Optional<QuoteAcceptance> findByQuotationId(Long quotationId);
    Optional<QuoteAcceptance> findByToken(String token);
    
    // Find acceptance by quotation and client (client-specific acceptance)
    Optional<QuoteAcceptance> findByQuotationIdAndClientId(Long quotationId, Long clientId);
}   
     