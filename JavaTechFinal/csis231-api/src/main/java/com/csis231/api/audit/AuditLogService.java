package com.csis231.api.audit;

import com.csis231.api.user.User;
import com.csis231.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditLogService(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    // Log an action to the audit trail
    @Transactional
    public AuditLog logAction(Long userId, String entityName, Long entityId, String action, String description) {
        User user = null;
        if (userId != null) {
            Optional<User> userOptional = userRepository.findById(userId);
            user = userOptional.orElse(null);
        }
        AuditLog auditLog = new AuditLog(null, user, entityName, entityId, action, description);
        return auditLogRepository.save(auditLog);
    }

    // Get audit logs for a specific entity
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsForEntity(String entityName, Long entityId) {
        return auditLogRepository.findByEntityNameAndEntityId(entityName, entityId);
    }

    // Get audit logs for a specific user
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsForUser(Long userId) {
        return auditLogRepository.findByUserId(userId);
    }

    // Get all audit logs filtered by user permissions
    // Users can only see audit logs for actions they performed
    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogsForUser(Long currentUserId) {
        if (currentUserId == null) {
            return List.of(); // Return empty list if no user ID provided
        }
        // Users can only see audit logs for actions they performed
        return auditLogRepository.findByUserId(currentUserId);
    }
}