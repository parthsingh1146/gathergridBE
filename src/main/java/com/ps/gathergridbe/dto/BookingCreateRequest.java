
package com.ps.gathergridbe.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record BookingCreateRequest(
        @NotNull UUID eventId
) {
}

