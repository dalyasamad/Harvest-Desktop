package  com.csis231.api.orderitem;

import com.csis231.api.order.Order;
import com.csis231.api.product.Product;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="order_id")
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private Order order;

    @ManyToOne
    @JoinColumn(name="product_id")
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private Product product;

    private String description;

    @Column
    private Integer qty;

    @Column(name="unit_price")
    private BigDecimal unitPrice;

    @Column(name="line_total")
    private BigDecimal lineTotal;

    public OrderItem() {}
    public OrderItem(Long id,Order order,Product product,String description,Integer qty,BigDecimal unitPrice,BigDecimal lineTotal){
        this.id = id;
        this.order = order;
        this.product = product;
        this.description = description;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }
    //getters and stters
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public Order getOrder() {return order;}
    public void setOrder(Order order) {this.order = order;}
    public BigDecimal getUnitPrice() {return unitPrice;}
    public void setUnitPrice(BigDecimal unitPrice) {this.unitPrice = unitPrice;}
    public BigDecimal getLineTotal() {return lineTotal;}
    public void setLineTotal(BigDecimal lineTotal) {this.lineTotal = lineTotal;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    public Integer getQty() {return qty;}
    public void setQty(Integer qty) {this.qty = qty;}
    public Product getProduct() {return product;}
    public void setProduct(Product product){this.product = product;}
}