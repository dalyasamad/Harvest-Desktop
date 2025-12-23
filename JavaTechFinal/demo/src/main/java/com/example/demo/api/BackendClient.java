package com.example.demo.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

public class BackendClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper;
    private String authToken = null;

    private final String baseUrl;

    public BackendClient() {
        // Configure ObjectMapper to handle Java 8 time types
        this.mapper = new ObjectMapper();
        // Automatically discover and register all Jackson modules on the classpath
        // This will include JavaTimeModule if jackson-datatype-jsr310 is present
        this.mapper.findAndRegisterModules();
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // Handle circular references and ignore them
        this.mapper.configure(DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, false);
        this.mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);Properties props = new Properties();
        try {
            props.load(getClass().getResourceAsStream("/client.properties"));
            this.baseUrl = props.getProperty("backend.baseUrl", "http://localhost:8080");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void clearAuthToken() {
        this.authToken = null;
    }
    private HttpRequest.Builder builder(String uri) {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + uri));

        if (authToken != null) {
            b.header("Authorization", "Bearer " + authToken);
        }
        return b;
    }

    // ---------- Helper HTTP Methods ----------

    public <T> T get(String uri, Class<T> responseType) throws IOException, InterruptedException {
        HttpRequest req = builder(uri).GET().build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("GET " + uri + " failed: " + res.body());
    }

    public <T> T post(String uri, Object body, Class<T> responseType) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(body);

        HttpRequest req = builder(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("POST " + uri + " failed: " + res.body());
    }

    public <T> T postWithQueryParam(String uri, String queryParam, Class<T> responseType) throws IOException, InterruptedException {
        String fullUri = uri + (uri.contains("?") ? "&" : "?") + queryParam;
        HttpRequest req = builder(fullUri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            if (res.body() == null || res.body().trim().isEmpty()) {
                return null;
            }
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("POST " + fullUri + " failed: " + res.body());
    }

    public <T> T put(String uri, Object body, Class<T> responseType) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(body);

        HttpRequest req = builder(uri)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("PUT " + uri + " failed: " + res.body());
    }

    public void delete(String uri) throws IOException, InterruptedException {
        HttpRequest req = builder(uri).DELETE().build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new RuntimeException("DELETE " + uri + " failed: " + res.body());
        }
    }

    public <T> T patch(String uri, Object body, Class<T> responseType) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(body);

        HttpRequest req = builder(uri)
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("PATCH " + uri + " failed: " + res.body());
    }

    public <T> java.util.List<T> getList(String uri, Class<T> elementType) throws IOException, InterruptedException {
        HttpRequest req = builder(uri).GET().build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            String responseBody = res.body();
            if (responseBody == null || responseBody.trim().isEmpty()) {
                return new java.util.ArrayList<>();
            }
            try {
                return mapper.readValue(responseBody, 
                        mapper.getTypeFactory().constructCollectionType(java.util.List.class, elementType));
            } catch (Exception e) {
                // Log the error with partial response for debugging
                String preview = responseBody.length() > 500 ? responseBody.substring(0, 500) + "..." : responseBody;
                throw new RuntimeException("Failed to parse JSON response from " + uri + 
                    ". Response length: " + responseBody.length() + 
                    ". Preview: " + preview + 
                    ". Error: " + e.getMessage(), e);
            }
        }
        throw new RuntimeException("GET " + uri + " failed with status " + res.statusCode() + ": " + res.body());
    }
}