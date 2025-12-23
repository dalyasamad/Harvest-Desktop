package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Quotation {
    private Long id;
    
    @JsonProperty("quoteNumber")
    private String quoteNumber;
    
    private Long clientId;
    private String clientName;
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    private Client client;
    
    private QuotationStatus status;
    
    @JsonProperty("validUntil")
    private LocalDate validUntil;
    
    private BigDecimal subtotal;
    
    @JsonProperty("createdBy")
    private Long createdBy;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    private List<QuotationItem> items;

    public Quotation() {}

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuoteNumber() {
        return quoteNumber;
    }

    public void setQuoteNumber(String quoteNumber) {
        this.quoteNumber = quoteNumber;
    }

    public Long getClientId() {
        if (client != null && client.getId() != null) {
            return client.getId();
        }
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        if (client != null && client.getName() != null) {
            return client.getName();
        }
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public QuotationStatus getStatus() {
        return status;
    }

    public void setStatus(QuotationStatus status) {
        this.status = status;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<QuotationItem> getItems() {
        return items;
    }
    
    public void setItems(List<QuotationItem> items) {
        this.items = items;
    }
}

