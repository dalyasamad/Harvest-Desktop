package com.csis231.api.invoiceitem;

import java.math.BigDecimal;

public class ProductRevenueDTO {
    private Long productId;
    private String productName;
    private BigDecimal totalRevenue;
    private Integer totalQuantity;

    public ProductRevenueDTO() {}

    // Constructor for JPQL - SUM() returns Long for Integer columns
    public ProductRevenueDTO(Long productId, String productName, BigDecimal totalRevenue, Long totalQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
        this.totalQuantity = totalQuantity != null ? totalQuantity.intValue() : 0;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}

