package com.csis231.api.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable @NotNull @Positive Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Get user by email
    @GetMapping("/by-email")
    public ResponseEntity<User> getUserByEmail(@RequestParam @NotBlank @Email String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    // Create new user
    @PostMapping
    public ResponseEntity<User> createUser(
            @RequestParam(value = "userId", required = false, defaultValue = "0") Long currentUserId,
            @Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.saveUser(currentUserId, user));
    }

    // Update existing user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId,
            @Valid @RequestBody User user) {
        user.setId(id);
        return ResponseEntity.ok(userService.saveUser(currentUserId, user));
    }

    // Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam("userId") @NotNull @Positive Long currentUserId) {
        userService.deleteUser(currentUserId, id);
        return ResponseEntity.noContent().build();
    }
}