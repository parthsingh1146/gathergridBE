package com.ps.gathergridbe.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventCreateRequest(
        @NotBlank
        @Size(max = 150)
        String title,

        @NotNull
        @Min(1)
        Integer totalSeats,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal price,

        @NotBlank
        String city,

        @NotBlank
        String description,

        String posterUrl,

        @NotNull
        LocalDateTime startsAt,

        @NotNull
        LocalDateTime endsAt
) {
}
