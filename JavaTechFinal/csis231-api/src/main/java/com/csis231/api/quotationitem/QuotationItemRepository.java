package com.csis231.api.quotationitem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuotationItemRepository extends JpaRepository<QuotationItem, Long> {
    List<QuotationItem>findByQuotationId(Long quotationId);
}   
