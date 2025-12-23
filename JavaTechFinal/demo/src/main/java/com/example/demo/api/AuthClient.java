package com.example.demo.api;

import com.example.demo.model.AuthResponse;
import com.example.demo.model.LoginRequest;

public class AuthClient {

    private final BackendClient backend;

    public AuthClient() {
        this.backend = new BackendClient();
    }

    public AuthClient(BackendClient backend) {
        this.backend = backend;
    }

    public AuthResponse login(LoginRequest request) {
        try {
            AuthResponse response = backend.post(
                    "/api/auth/login",
                    request,
                    AuthResponse.class
            );

            // Save token inside BackendClient
            backend.setAuthToken(response.getToken());

            // Initialize session
            SessionManager.getInstance().initializeSession(response);

            return response;
        } catch (Exception e) {
            throw new RuntimeException("Login failed", e);
        }
    }
}
