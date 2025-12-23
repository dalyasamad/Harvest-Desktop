package com.csis231.api.user;

import com.csis231.api.audit.AuditLogService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService{
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, AuditLogService auditLogService, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
    }

    // Get all users
    @Transactional(readOnly=true)
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    // Get user by ID
    @Transactional(readOnly=true)
    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(()->new RuntimeException("user not found"));
    }

    // Get user by email
    public User getUserByEmail(String email){
        return userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("email not found"));
    }

    // Create or update user
    @Transactional
    public User saveUser(Long currentUserId, User user){
        boolean isUpdate = user.getId() != null;
        
        // If updating, check if password needs to be encoded
        if (isUpdate) {
            User existingUser = userRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("user not found"));
            String newPassword = user.getPassword();
            
            // Only encode if password is provided and not already hashed
            if (newPassword != null && !newPassword.isEmpty() && 
                !newPassword.startsWith("$2a$") && !newPassword.startsWith("$2b$")) {
                user.setPassword(passwordEncoder.encode(newPassword));
            } else if (newPassword == null || newPassword.isEmpty()) {
                // Keep existing password if not provided
                user.setPassword(existingUser.getPassword());
            }
        } else {
            // For new users, always encode the password if it's not already hashed
            String password = user.getPassword();
            if (password != null && !password.isEmpty() && 
                !password.startsWith("$2a$") && !password.startsWith("$2b$")) {
                user.setPassword(passwordEncoder.encode(password));
            }
        }
        
        User saved = userRepository.save(user);
        
        // For self-registration (userId=0), use the newly created user's ID for audit logging
        Long auditUserId = (currentUserId != null && currentUserId > 0) ? currentUserId : saved.getId();
        auditLogService.logAction(auditUserId, "user", saved.getId(),
                isUpdate ? "Update user" : "Create user",
                isUpdate ? "Updated user: " + saved.getEmail()
                        : "Created new user: " + saved.getEmail() + " with role: " + saved.getRole());

        return saved;
    }

    // Delete user
    @Transactional
    public void deleteUser(Long currentUserId, Long userId){
        User user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("user not found"));
        auditLogService.logAction(currentUserId, "user", user.getId(), "Delete user",
                "deleted user: " + user.getEmail());
        userRepository.delete(user);
    }

    // Get active users only
    @Transactional
    public List<User> getActiveUsers(){
        return userRepository.findByActiveTrue();
    }

    // Deactivate user (soft delete)
    @Transactional
    public void deactivateUser(Long currentUserId, Long userId){
        User user = getUserById(userId);
        user.setActive(false);
        userRepository.save(user);
        auditLogService.logAction(currentUserId, "user", user.getId(), "Deactivate user", user.getEmail());
        userRepository.delete(user);
    }
}