package com.csis231.api.client;

import com.csis231.api.audit.AuditLogService;
import com.csis231.api.client.Client;
import com.csis231.api.client.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final AuditLogService auditLogService;

    public ClientService(ClientRepository clientRepository, AuditLogService auditLogService) {
        this.clientRepository = clientRepository;
        this.auditLogService = auditLogService;
    }

    // Get all clients
    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // Get client by ID
    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new RuntimeException("Client not found"));
    }

    // Get client by email
    @Transactional(readOnly = true)
    public Client getClientByEmail(String email) {
        return clientRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Client not found with email: " + email));
    }

    // Save or update client with audit logging
    @Transactional
    public Client saveClient(Long userId, Client clientData) {
        boolean isUpdate = clientData.getId() != null;
        Client savedClient = clientRepository.save(clientData);
        auditLogService.logAction(userId, "Client", savedClient.getId(), isUpdate ? "UPDATE" : "CREATE", isUpdate ? ("Updated Client"+savedClient.getName()+"with ID:"+savedClient.getId()) : ("Created Client"+savedClient.getName()+"with ID:"+savedClient.getId()));
        return savedClient;
    }

    // Delete client with audit logging
    @Transactional
    public void deleteClient(Long userId, Long id) {
        Client client = clientRepository.findById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        clientRepository.delete(client);
        auditLogService.logAction(userId, "Client", id, "DELETE", "Deleted Client"+client.getName()+"with ID:"+id);
    }

    // Update client contact info with audit logging
    @Transactional
    public Client updateContactInfo(Long userId, Long id, String email, String phone) {
        Client client = clientRepository.findById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setEmail(email);
        client.setPhone(phone);
        Client savedClient = clientRepository.save(client);
        auditLogService.logAction(userId, "Client", savedClient.getId(), "UPDATE", "Updated Contact Info for Client"+savedClient.getName()+"with ID:"+savedClient.getId());
        return savedClient;
    }

    // Get clients who have ordered from a specific supplier
    @Transactional(readOnly = true)
    public List<Client> getClientsBySupplier(Long supplierUserId) {
        return clientRepository.findClientsBySupplierUserId(supplierUserId);
    }
}