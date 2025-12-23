package com.csis231.api.user;

import com.csis231.api.config.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
        }

        if (!user.isActive()) {
            return ResponseEntity.status(401).body(Map.of("error", "User account is inactive"));
        }

        // Check if password is hashed (starts with $2a$ or $2b$) or plain text
        boolean passwordMatches;
        if (user.getPassword().startsWith("$2a$") || user.getPassword().startsWith("$2b$")) {
            // Password is already hashed, use BCrypt to verify
            passwordMatches = passwordEncoder.matches(req.getPassword(), user.getPassword());
        } else {
            // Password is plain text (legacy), compare directly but also update to hashed
            passwordMatches = user.getPassword().equals(req.getPassword());
            if (passwordMatches) {
                // Update password to hashed version
                user.setPassword(passwordEncoder.encode(req.getPassword()));
                userRepository.save(user);
            }
        }

        if (!passwordMatches) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole(), user.getId());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "role", user.getRole(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "userId", user.getId(),
                "loginAt", LocalDateTime.now().toString()
        ));
    }

    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}