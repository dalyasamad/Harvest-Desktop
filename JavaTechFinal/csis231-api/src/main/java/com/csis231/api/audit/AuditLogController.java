package com.csis231.api.audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST controller for audit log operations
 * Provides endpoints for retrieving audit trail data
 */
@RestController
@RequestMapping("/api/audit")
public class AuditLogController {
    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /**
     * Get audit logs for a specific entity
     * @param entityName name of the entity (e.g., "User", "Product")
     * @param entityId ID of the entity
     * @return list of audit log entries for the entity
     */
    @GetMapping("/entity")
    public ResponseEntity<List<AuditLog>> getAuditLogsForEntity(
            @RequestParam @NotBlank String entityName,
            @RequestParam @NotNull @Positive Long entityId) {
        List<AuditLog> logs = auditLogService.getAuditLogsForEntity(entityName, entityId);
        return ResponseEntity.ok(logs);
    }

    /**
     * Get audit logs for a specific user
     * @param userId ID of the user
     * @return list of audit log entries for the user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AuditLog>> getAuditLogsForUser(@PathVariable @NotNull @Positive Long userId) {
        List<AuditLog> logs = auditLogService.getAuditLogsForUser(userId);
        return ResponseEntity.ok(logs);
    }

    /**
     * Get all audit logs filtered by current user's permissions
     * Suppliers see only their own audit logs
     * Clients see only their own audit logs
     * @param currentUserId ID of the current user requesting the logs
     * @return list of audit log entries the user is allowed to see
     */
    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllAuditLogs(@RequestParam("userId") @NotNull @Positive Long currentUserId) {
        List<AuditLog> logs = auditLogService.getAllAuditLogsForUser(currentUserId);
        return ResponseEntity.ok(logs);
    }
}