package  com.csis231.api.quotation;

import com.csis231.api.client.Client;
import com.csis231.api.common.QuotationStatus;
import com.csis231.api.quotationitem.QuotationItem;
import  jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name="quotations")
public class Quotation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="quote_number",unique=true)
    private String quoteNumber;

    @ManyToOne (fetch =  FetchType.EAGER)
    @JoinColumn(name="client_id",nullable = true)
    private  Client client;

    @Enumerated(EnumType.STRING)
    private QuotationStatus status=QuotationStatus.DRAFT;

    @Column(name="valid_until")
    private LocalDate validUntil;

    private BigDecimal subtotal=BigDecimal.ZERO;

    @Column (name="created_by")
    private Long createdBy;

    @Column(name="created_at")
    private LocalDateTime createdAt=LocalDateTime.now();

    @OneToMany(mappedBy="quotation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuotationItem>items=new ArrayList<>();


    //getters and setters
    public Quotation() {}
    public Quotation(String quoteNumber,Client client,QuotationStatus status,LocalDate validUntil,BigDecimal subtotal,Long createdBy,List<QuotationItem>items){
        this.quoteNumber=quoteNumber; this.client=client; this.status=status; this.validUntil=validUntil; this.subtotal=subtotal; this.createdBy=createdBy; this.items=items; this.createdAt=LocalDateTime.now();}
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getQuoteNumber() {return quoteNumber;}
    public void setQuoteNumber(String quoteNumber) {this.quoteNumber = quoteNumber;}
    public Client getClient() {return client;}
    public void setClient(Client client) {this.client = client;}
    public QuotationStatus getStatus() {return status;}
    public void setStatus(QuotationStatus status) {this.status = status;}
    public LocalDate getValidUntil() {return validUntil;}
    public void setValidUntil(LocalDate validUntil) {this.validUntil = validUntil;}
    public BigDecimal getSubtotal() {return subtotal;}
    public void setSubtotal(BigDecimal subtotal) {this.subtotal = subtotal;}
    public Long getCreatedBy() {return createdBy;}
    public void setCreatedBy(Long createdBy) {this.createdBy = createdBy;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
    public List<QuotationItem> getItems() {return items;}
    public void setItems(List<QuotationItem> items) {this.items = items;}
}