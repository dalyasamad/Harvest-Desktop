package com.csis231.api.user;

import com.csis231.api.supplier.Supplier;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name="users")
public class User {

    public enum Role { SUPPLIER, CLIENT }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @NotBlank
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
    @OneToOne(mappedBy = "user")
    @JsonIgnore  // Prevent circular reference in JSON serialization
    private Supplier supplier;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private  boolean active=true;
    public User() {}

    public User(String email, String fullName, String password,String role) {
        this.email = email;
        this.fullName = fullName;
        this.password = password;
        this.role=role;
        this.active=true;
    }
    //getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public   boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    public boolean isSupplier() { return this.role.equals("SUPPLIER"); }
}
