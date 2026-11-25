package com.ps.gathergridbe.dto;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Length;

public record RegisterRequest(
        // fields + validation annotations
        @NotBlank @Size(max = 100)
        String name ,
        @Email @NotBlank @Size(max = 254)
        String email,
        String phoneNo,
        @NotBlank @Size(min = 8)
        String password
) { }
