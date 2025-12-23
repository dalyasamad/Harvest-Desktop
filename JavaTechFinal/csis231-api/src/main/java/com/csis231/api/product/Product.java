package  com.csis231.api.product;

import com.csis231.api.supplier.Supplier;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
@Table(name="products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String unit;

    @NotNull
    private  BigDecimal price;

    @Column(name="stock_quantity",nullable=false)
    private Integer stockQuantity;

    @Column(name="is_active")
    private Boolean isActive;

    @Column(name="created_at")
    private java.time.LocalDateTime createdAt=java.time.LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name="supplier_id", referencedColumnName = "id")
    @JsonIgnore  // Prevent circular reference in JSON serialization
    private Supplier supplier;

    //getters and setters
    public Product(){}
    public Product(String name, String description, String unit, BigDecimal price, Integer stockQuantity, Boolean isActive) {this.name=name; this.description=description; this.unit=unit; this.price=price; this.stockQuantity=stockQuantity; this.isActive=isActive;}
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    public String getUnit() {return unit;}
    public void setUnit(String unit) {this.unit = unit;}
    public BigDecimal getPrice() {return price;}
    public void setPrice(BigDecimal price) {this.price = price;}
    public Integer getStockQuantity() {return stockQuantity;}
    public void setStockQuantity(Integer stockQuantity) {this.stockQuantity = stockQuantity;}
    public Boolean getIsActive() {return isActive;}
    public void setIsActive(Boolean isActive) {this.isActive = isActive;}
    public java.time.LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(java.time.LocalDateTime createdAt) {this.createdAt = createdAt;}
    
    public Supplier getSupplier() {return supplier;}
    public void setSupplier(Supplier supplier) {this.supplier = supplier;}
}

