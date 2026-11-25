package com.ps.gathergridbe.dto;
import com.ps.gathergridbe.enums.UserRole;

import java.util.UUID;

public record AuthResponse(
       String token,
       UUID userId,
       String name,
       String email,
       UserRole role) {
}
