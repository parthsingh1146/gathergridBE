package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PatchMapping("/users/{userId}/promote-organizer")
    public ResponseEntity<Object> promoteToOrganizer(@PathVariable UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        user.setRole(UserRole.ORGANIZER);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "User promoted to ORGANIZER successfully",
                "email", user.getEmail(),
                "role", user.getRole().name()
        ));
    }
}
