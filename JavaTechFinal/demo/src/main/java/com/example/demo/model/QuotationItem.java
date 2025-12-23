package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class QuotationItem {
    private Long id;
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    private Quotation quotation;
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    private Product product;
    
    private Integer qty;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    public QuotationItem() {}

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
    
    public Quotation getQuotation() {
        return quotation;
    }
    
    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
    
    public String getProductName() {
        return product != null ? product.getName() : "N/A";
    }
}

