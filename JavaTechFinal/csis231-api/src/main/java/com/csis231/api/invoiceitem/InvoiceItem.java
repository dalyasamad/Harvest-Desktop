
package com.csis231.api.invoiceitem;

import com.csis231.api.invoice.Invoice;
import com.csis231.api.product.Product;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "invoice_items")
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "invoice_id")
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private Invoice invoice;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private Product product;

    private String description;

    @Column(nullable = false)
    private Integer qty;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false)
    private BigDecimal lineTotal;

    public InvoiceItem() {}
    public InvoiceItem( long id,Invoice invoice,Product product,String description,Integer qty,BigDecimal unitPrice,BigDecimal lineTotal){
        this.id = id;
        this.invoice = invoice;
        this.product = product;
        this.description = description;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
        this.product=product;
        this.invoice=invoice;
    }
    //getters and setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}