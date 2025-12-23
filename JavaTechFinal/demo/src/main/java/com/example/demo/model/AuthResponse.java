package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// Model for authentication response from backend
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {
    private String token;
    @JsonProperty("userId")
    private Long id;
    private String email;
    private String fullName;
    private String role;

    public AuthResponse() {}

    // Constructor with JSON property mapping
    public AuthResponse(
            @JsonProperty("token") String token,
            @JsonProperty("email") String email,
            @JsonProperty("fullName") String fullName,
            @JsonProperty("role") String role,
            @JsonProperty("userId") Long id) {
        this.token = token;
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    // Getters and setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = this.fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}