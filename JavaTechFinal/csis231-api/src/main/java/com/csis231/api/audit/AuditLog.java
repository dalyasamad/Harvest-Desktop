package com.csis231.api.audit;

import com.csis231.api.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity class for audit log entries
 * Tracks user actions and system events for security and monitoring
 */
@Entity
@Table(name="audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // User who performed the action
    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    // Name of the entity that was modified (e.g., "User", "Product")
    @Column(name="entity_name")
    private String entityName;

    // ID of the entity that was modified
    @Column(name="entity_id")
    private long entityId;

    // Action performed (e.g., "CREATE", "UPDATE", "DELETE")
    private String action;

    // Detailed description of the action
    private String Description;

    // Timestamp when the action was logged
    @Column(name="created_at")
    private LocalDateTime createdAt=LocalDateTime.now();

    public AuditLog() {}

    /**
     * Constructor for creating audit log entries
     */
    public AuditLog(Long id, User user, String entityName, long entityId, String action, String Description){
        this.id = id;
        this.user = user;
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.Description = Description;
    }

    // Getters and setters
    public long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getEntityName() {return entityName;}
    public void setEntityName(String entityName) {this.entityName = entityName;}

    public long getEntityId() {return entityId;}
    public void setEntityId(long entityId) {this.entityId = entityId;}

    public String getAction() {return action;}
    public void setAction(String action) {this.action = action;}

    public String getDescription() {return Description;}
    public void setDescription(String Description) {this.Description = Description;}
}