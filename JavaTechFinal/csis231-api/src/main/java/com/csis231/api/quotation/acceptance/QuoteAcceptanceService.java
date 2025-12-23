package com.csis231.api.quotation.acceptance;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.client.Client;
import com.csis231.api.client.ClientService;
import com.csis231.api.common.QuotationStatus;
import com.csis231.api.quotation.Quotation;
import com.csis231.api.quotation.QuotationRepository;
import com.csis231.api.quotation.QuotationService;
import com.csis231.api.user.User;
import com.csis231.api.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class QuoteAcceptanceService {

    private final QuoteAcceptanceRepository quoteAcceptanceRepository;
    private final QuotationRepository quotationRepository;
    private final AuditLogService auditLogService;
    private final QuotationService quotationService;
    private final UserService userService;
    private final ClientService clientService;

    public QuoteAcceptanceService(QuoteAcceptanceRepository quoteAcceptanceRepository, 
                                 QuotationRepository quotationRepository, 
                                 AuditLogService auditLogService, 
                                 QuotationService quotationService,
                                 UserService userService,
                                 ClientService clientService) {
        this.quoteAcceptanceRepository = quoteAcceptanceRepository;
        this.quotationRepository = quotationRepository;
        this.auditLogService = auditLogService;
        this.quotationService = quotationService;
        this.userService = userService;
        this.clientService = clientService;
    }
// when  a client accepts, it marks it as accepted(updates status)+timestamp  thats why quote acceptanc is not ina seperat file

    @Transactional
    public QuoteAcceptance acceptQuotation(Long quotationId,
                                           Long currentUserId,
                                           String signedBy) {

        Quotation quotation = quotationService.getQuotationById(quotationId);
        
        // Validate client ownership if currentUserId is provided
        Client client = null;
        if (currentUserId != null) {
            User user = userService.getUserById(currentUserId);
            if (!"CLIENT".equalsIgnoreCase(user.getRole())) {
                throw new RuntimeException("Only clients can accept quotations");
            }
            
            // Get client by user email
            try {
                client = clientService.getClientByEmail(user.getEmail());
            } catch (Exception e) {
                throw new RuntimeException("Client profile not found for user: " + user.getEmail());
            }
            
            // Check if this client has already accepted this quotation
            // All clients can accept any quotation - the quotation.client field is only for initial targeting
            Optional<QuoteAcceptance> existingAcceptance = quoteAcceptanceRepository.findByQuotationIdAndClientId(quotationId, client.getId());
            if (existingAcceptance.isPresent() && existingAcceptance.get().isAccepted()) {
                throw new RuntimeException("You have already accepted this quotation");
            }
        } else {
            throw new RuntimeException("User ID is required to accept a quotation");
        }
        
        // Validate quotation is not rejected (globally)
        if (quotation.getStatus() == QuotationStatus.REJECTED) {
            throw new RuntimeException("Cannot accept a rejected quotation");
        }
        
        // Validate quotation is still valid (valid_until date hasn't passed)
        if (quotation.getValidUntil() != null && quotation.getValidUntil().isBefore(LocalDate.now())) {
            throw new RuntimeException("Quotation has expired. Valid until: " + quotation.getValidUntil());
        }
        
        // DO NOT assign quotation to client - quotations remain available to all clients
        // The quotation.client field is only for initial targeting when supplier creates it
        // Multiple clients can accept the same quotation independently

        // Get or create client-specific acceptance record
        QuoteAcceptance qa = quoteAcceptanceRepository.findByQuotationIdAndClientId(quotationId, client.getId())
                .orElse(null);
        if (qa == null) {
            qa = new QuoteAcceptance();
            qa.setQuotation(quotation);
            qa.setClient(client);
            qa.setToken(java.util.UUID.randomUUID().toString());
        }
        
        qa.setAccepted(true);
        qa.setSignedAt(java.time.LocalDateTime.now());

        if (signedBy != null && !signedBy.isBlank()) {
            qa.setSignedBy(signedBy);
        } else {
            qa.setSignedBy(client.getName() != null ? client.getName() : "user-" + currentUserId);
        }

        QuoteAcceptance saved = quoteAcceptanceRepository.save(qa);

        // DO NOT automatically create an order - client must explicitly checkout
        // Order will be created when client chooses to checkout
        
        auditLogService.logAction(
                currentUserId,
                "QuoteAcceptance",
                saved.getId(),
                "ACCEPT_QUOTATION",
                "Quotation " + quotationId + " accepted by client " + client.getId() + " (" + saved.getSignedBy() + ")"
        );

        return saved;
    }

    @Transactional
    public QuoteAcceptance markRejected(Long currentUserId, Long quotationId, String reason) {
        Quotation quotation = quotationService.getQuotationById(quotationId);
        
        // Validate client ownership if currentUserId is provided
        Client client = null;
        if (currentUserId != null) {
            User user = userService.getUserById(currentUserId);
            if (!"CLIENT".equalsIgnoreCase(user.getRole())) {
                throw new RuntimeException("Only clients can reject quotations");
            }
            
            // Get client by user email
            try {
                client = clientService.getClientByEmail(user.getEmail());
            } catch (Exception e) {
                throw new RuntimeException("Client profile not found for user: " + user.getEmail());
            }
            
            // All clients can reject any quotation - no restriction based on quotation.client
        } else {
            throw new RuntimeException("User ID is required to reject a quotation");
        }
        
        // Get or create client-specific acceptance record
        QuoteAcceptance acceptance = quoteAcceptanceRepository.findByQuotationIdAndClientId(quotationId, client.getId())
                .orElse(null);
        if (acceptance == null) {
            acceptance = new QuoteAcceptance();
            acceptance.setQuotation(quotation);
            acceptance.setClient(client);
            acceptance.setToken(java.util.UUID.randomUUID().toString());
        }
        
        acceptance.setAccepted(false);
        if (reason != null && !reason.isEmpty()) {
            acceptance.setSignedBy("Rejected: " + reason);
        } else {
            acceptance.setSignedBy(client.getName() != null ? "Rejected by " + client.getName() : "Rejected by user-" + currentUserId);
        }
        acceptance.setSignedAt(LocalDateTime.now());
        
        QuoteAcceptance saved = quoteAcceptanceRepository.save(acceptance);
        
        // Log audit action
        auditLogService.logAction(
                currentUserId,
                "QuoteAcceptance",
                saved.getId(),
                "REJECT_QUOTATION",
                "Quotation " + quotationId + " rejected by client " + client.getId() + ". Reason: " + (reason != null ? reason : "No reason provided")
        );
        
        return saved;
    }


    @Transactional(readOnly = true)
    public QuoteAcceptance getAcceptanceForQuotation(Long quotationId) {
        return quoteAcceptanceRepository.findByQuotationId(quotationId).orElse(null);
    }
    
    // Get acceptance for a specific client and quotation (client-specific)
    @Transactional(readOnly = true)
    public QuoteAcceptance getAcceptanceForQuotationAndClient(Long quotationId, Long clientId) {
        return quoteAcceptanceRepository.findByQuotationIdAndClientId(quotationId, clientId).orElse(null);
    }

    @Transactional(readOnly = true)
    public QuoteAcceptance getAcceptanceByToken(String token) {
        return quoteAcceptanceRepository.findByToken(token).orElseThrow(() -> new RuntimeException("Invalid or expired token"));
    }
}
