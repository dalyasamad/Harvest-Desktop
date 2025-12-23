package  com.csis231.api.quotation.acceptance;

import com.csis231.api.client.Client;
import com.csis231.api.quotation.Quotation;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quote_acceptance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"quotation_id", "client_id"})
})
public class QuoteAcceptance {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name="quotation_id")
    private Quotation quotation;

    @ManyToOne(optional=false)
    @JoinColumn(name="client_id")
    private Client client;

    private String token;
    private boolean accepted;

    @Column(name="signed_at")
    private LocalDateTime signedAt;
    @Column(name="signed_by")
    private  String signedBy;
    public QuoteAcceptance() {}
    public QuoteAcceptance(Long id, Quotation quotation, Client client, String token, boolean accepted, LocalDateTime signedAt, String signedBy){
        this.id = id;
        this.quotation = quotation;
        this.client = client;
        this.token = token;
        this.accepted = accepted;
        this.signedAt = signedAt;
        this.signedBy = signedBy;
    }
    
    public long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    //getters and setters
    public Quotation getQuotation() {return quotation;}
    public void setQuotation(Quotation quotation) {this.quotation = quotation;}
    
    public Client getClient() {return client;}
    public void setClient(Client client) {this.client = client;}
    
    public String getToken() {return token;}
    public void setToken(String token) {this.token = token;}
    public void setAccepted(boolean accepted) {this.accepted = accepted;}
    public boolean isAccepted() {return accepted;}
    public void setSignedAt(LocalDateTime signedAt) {this.signedAt = signedAt;}
    public LocalDateTime getSignedAt() {return signedAt;}
    public void setSignedBy(String signedBy) {this.signedBy = signedBy;}
    public String getSignedBy() {return signedBy;}

}
