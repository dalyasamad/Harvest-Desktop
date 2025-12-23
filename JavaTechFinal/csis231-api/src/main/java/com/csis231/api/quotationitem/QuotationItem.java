package com.csis231.api.quotationitem;


import com.csis231.api.product.Product;
import com.csis231.api.quotation.Quotation;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;


@Entity
@Table(name = "quotation_items")
public  class QuotationItem {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="quotation_id")
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private Quotation quotation;

    @ManyToOne
    @JoinColumn(name="product_id")
    private Product product;

    @Column(nullable=false)
    private Integer qty;

    @Column(nullable=false,name="unit_price")
    private BigDecimal unitPrice;

    @Column(name="line_total",nullable=false)
    private BigDecimal lineTotal;


    //getters and setter
    public QuotationItem(){}
    public QuotationItem(Quotation quotation,Product product,Integer qty,BigDecimal unitPrice,BigDecimal lineTotal){this.quotation=quotation;this.product=product;this.qty=qty;this.unitPrice=unitPrice;this.lineTotal=lineTotal;}
    public Long getId() {return id;}
    public void setId(  Long id) {this.id = id;}
    public Quotation getQuotation() {return quotation;}
    public void setQuotation(Quotation quotation) {this.quotation = quotation;}
    public Product getProduct() {return product;}
    public void setProduct(Product product) {this.product = product;}
    public int getQty() {return qty;}
    public void setQty(Integer qty) {this.qty = qty;}
    public BigDecimal getLineTotal() {return lineTotal;}
    public BigDecimal getUnitPrice() {return unitPrice;}
    public void setUnitPrice(BigDecimal unitPrice) {this.unitPrice = unitPrice;}
    public void setLineTotal(BigDecimal lineTotal) {this.lineTotal = lineTotal;}


}