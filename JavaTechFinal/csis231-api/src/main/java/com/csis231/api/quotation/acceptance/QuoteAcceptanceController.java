package com.csis231.api.quotation.acceptance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quote-acceptance")
public class QuoteAcceptanceController {
    private final QuoteAcceptanceService quoteAcceptanceService;

    public QuoteAcceptanceController(QuoteAcceptanceService quoteAcceptanceService) {
        this.quoteAcceptanceService = quoteAcceptanceService;
    }

    // Accept a quotation
    @PostMapping("/accept")
    public ResponseEntity<QuoteAcceptance> acceptQuotation(
            @RequestParam("quotationId") @NotNull @Positive Long quotationId,
            @RequestParam(value = "userId", required = false) Long currentUserId,
            @Valid @RequestBody AcceptRequest body) {
        QuoteAcceptance acceptance = quoteAcceptanceService.acceptQuotation(quotationId, currentUserId, body.getSignedBy());
        return ResponseEntity.ok(acceptance);
    }

    // Reject a quotation
    @PostMapping("/reject")
    public ResponseEntity<QuoteAcceptance> rejectQuotation(
            @RequestParam("quotationId") @NotNull @Positive Long quotationId,
            @RequestParam(value = "userId", required = false) Long currentUserId,
            @Valid @RequestBody RejectRequest body) {
        QuoteAcceptance acceptance = quoteAcceptanceService.markRejected(currentUserId, quotationId, body.getReason());
        return ResponseEntity.ok(acceptance);
    }

    // Get acceptance for a quotation
    @GetMapping("/by-quotation/{quotationId}")
    public ResponseEntity<QuoteAcceptance> getAcceptanceForQuotation(@PathVariable @NotNull @Positive Long quotationId) {
        QuoteAcceptance acc = quoteAcceptanceService.getAcceptanceForQuotation(quotationId);
        return ResponseEntity.ok(acc);
    }
    
    // Get acceptance for a quotation and client (client-specific)
    @GetMapping("/by-quotation/{quotationId}/client/{clientId}")
    public ResponseEntity<QuoteAcceptance> getAcceptanceForQuotationAndClient(
            @PathVariable @NotNull @Positive Long quotationId,
            @PathVariable @NotNull @Positive Long clientId) {
        QuoteAcceptance acc = quoteAcceptanceService.getAcceptanceForQuotationAndClient(quotationId, clientId);
        if (acc == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(acc);
    }

    // Get acceptance by token
    @GetMapping("/by-token/{token}")
    public ResponseEntity<QuoteAcceptance> getAcceptanceByToken(@PathVariable @NotBlank String token) {
        QuoteAcceptance acc = quoteAcceptanceService.getAcceptanceByToken(token);
        return ResponseEntity.ok(acc);
    }

    // GET endpoint for accepting quotation
    @GetMapping("/accept")
    public QuoteAcceptance acceptQuotationGet(
            @RequestParam @NotNull @Positive Long quotationId,
            @RequestParam @NotNull @Positive Long userId,
            @RequestParam(required = false) String signedBy) {
        return quoteAcceptanceService.acceptQuotation(quotationId, userId, signedBy);
    }

    // Request model for accepting quotations
    public static class AcceptRequest {
        private String signedBy;
        private String token;

        public String getSignedBy() { return signedBy; }
        public void setSignedBy(String signedBy) { this.signedBy = signedBy; }

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    // Request model for rejecting quotations
    public static class RejectRequest {
        @NotBlank(message = "Reason is required")
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}