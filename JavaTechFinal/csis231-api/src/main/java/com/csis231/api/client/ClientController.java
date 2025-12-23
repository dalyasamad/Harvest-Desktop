package com.csis231.api.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Get all clients
    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        List<Client> clients = clientService.getAllClients();
        return ResponseEntity.ok(clients);
    }

    // Get client by ID
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable("id") @NotNull @Positive Long id) {
        Client client = clientService.getClientById(id);
        return ResponseEntity.ok(client);
    }

    // Get client by email
    @GetMapping("/by-email")
    public ResponseEntity<Client> getClientByEmail(@RequestParam @NotBlank @Email String email) {
        Client client = clientService.getClientByEmail(email);
        return ResponseEntity.ok(client);
    }

    // Create new client
    @PostMapping
    public ResponseEntity<Client> createClient(
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Client clientBody
    ) {
        Client saved = clientService.saveClient(currentUserId, clientBody);
        return ResponseEntity.ok(saved);
    }

    // Update existing client
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody Client clientBody
    ) {
        clientBody.setId(id);
        Client saved = clientService.saveClient(currentUserId, clientBody);
        return ResponseEntity.ok(saved);
    }

    // Update client contact info only
    @PatchMapping("/{id}/contact")
    public ResponseEntity<Client> updateClientContact(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody ContactUpdateRequest req
    ) {
        Client saved = clientService.updateContactInfo(
                currentUserId,
                id,
                req.getEmail(),
                req.getPhone()
        );
        return ResponseEntity.ok(saved);
    }

    // Delete client
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(
            @PathVariable("id") @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId
    ) {
        clientService.deleteClient(currentUserId, id);
        return ResponseEntity.noContent().build();
    }

    // Get clients who have ordered from a specific supplier
    @GetMapping("/supplier/{supplierUserId}")
    public ResponseEntity<List<Client>> getClientsBySupplier(@PathVariable @NotNull @Positive Long supplierUserId) {
        List<Client> clients = clientService.getClientsBySupplier(supplierUserId);
        return ResponseEntity.ok(clients);
    }

    // Request model for contact updates
    public static class ContactUpdateRequest {
        @NotBlank
        @Email
        private String email;
        private String phone;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }
}