package  com.csis231.api.order;

import com.csis231.api.client.Client;
import com.csis231.api.common.OrderStatus;
import com.csis231.api.orderitem.OrderItem;
import jakarta.persistence.*;import java.time.LocalDateTime;
import java.math.BigDecimal;

import java.util.List;

@Entity
@Table(name="orders")
public class Order {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name="quotation_id")
    private com.csis231.api.quotation.Quotation quotation;

    @Enumerated(EnumType.STRING)
    @Column
    private OrderStatus status=OrderStatus.PENDING;

    @Column(name="created_at")
    private LocalDateTime createdAt=LocalDateTime.now();

    @Column
    private BigDecimal subtotal=BigDecimal.ZERO;
    @OneToMany(mappedBy="order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items;

   ;

    public Order(){}
    public Order(Long id, Client client,OrderStatus status,LocalDateTime createdAt,BigDecimal subtotal,List<OrderItem>items){
        this.id = id;
        this.client = client;
        this.status = status;
        this.createdAt = createdAt;
        this.subtotal = subtotal;
        this.items = items;

    }

    //getters and setters
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}


    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public com.csis231.api.quotation.Quotation getQuotation() {
        return quotation;
    }

    public void setQuotation(com.csis231.api.quotation.Quotation quotation) {
        this.quotation = quotation;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
    public void setSubtotal(BigDecimal subtotal) {this.subtotal = subtotal;}
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
    public BigDecimal getTotal() {return this.subtotal;}
    public void setTotal(BigDecimal subtotal) {this.subtotal = subtotal;}

    public List<OrderItem> getItems() {
        return items;
    }
    public OrderStatus getStatus() {return status;}

    public void setStatus(OrderStatus status) {this.status = status;}


    public void setItems(List<OrderItem> items) {this.items = items;}

}