package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.AuthResponse;
import com.ps.gathergridbe.dto.LoginRequest;
import com.ps.gathergridbe.dto.SignupRequest;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.repository.UserRepository;
import com.ps.gathergridbe.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if(userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("User already exists with this email");
        }

        User user = new User(request.name() ,email, passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);
        String token = jwtService.generateAccessToken(savedUser);
        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,request.password()));
        User user = (User) authentication.getPrincipal();
        String token = jwtService.generateAccessToken(user);
        return new AuthResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
