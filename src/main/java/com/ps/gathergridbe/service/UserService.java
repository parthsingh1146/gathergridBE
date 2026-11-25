package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.RegisterRequest;
import com.ps.gathergridbe.dto.UserResponse;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest registerRequest){
        User user = new User(registerRequest.name(), registerRequest.email(), registerRequest.password());
        user.setPhoneNo(registerRequest.phoneNo());
        String userMail = normalizeEmail(user.getEmail());
        if(userRepository.existsByEmail(userMail)){
            throw new EntityExistsException("user with this email already exists");
        }
        user.setEmail(userMail);
        String rawPassword = registerRequest.password();
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(UserRole.STUDENT);
        userRepository.save(user);
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id){
        User user = userRepository.
                findById(id).
                orElseThrow(
                        ()->new EntityNotFoundException("User Not Found"));
        return UserResponse.from(user);
    }
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email){
        String normalizedEmail = normalizeEmail(email);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
