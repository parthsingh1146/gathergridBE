package com.ps.gathergridbe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AnnouncementCreateRequest(
        @NotNull UUID eventId,
        @NotBlank @Size(max = 150) String title,
        @NotBlank String message
) {}
