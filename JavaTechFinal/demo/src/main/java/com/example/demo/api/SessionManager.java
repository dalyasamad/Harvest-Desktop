package com.example.demo.api;

import com.example.demo.model.AuthResponse;

/**
 * Singleton session manager to store authentication state and BackendClient instance
 */
public class SessionManager {
    private static SessionManager instance;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private String currentUserFullName;
    private String currentUserEmail;

    private SessionManager() {
        this.backendClient = new BackendClient();
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void initializeSession(AuthResponse authResponse) {
        this.backendClient.setAuthToken(authResponse.getToken());
        this.currentUserId = authResponse.getId();
        this.currentUserRole = authResponse.getRole();
        this.currentUserFullName = authResponse.getFullName();
        this.currentUserEmail = authResponse.getEmail();
    }

    public void clearSession() {
        if (backendClient != null) {
            backendClient.clearAuthToken();
        }
        this.currentUserId = null;
        this.currentUserRole = null;
        this.currentUserFullName = null;
        this.currentUserEmail = null;
    }

    public BackendClient getBackendClient() {
        return backendClient;
    }

    public Long getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    public String getCurrentUserFullName() {
        return currentUserFullName;
    }

    public String getCurrentUserEmail() {
        return currentUserEmail;
    }
}

