package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.enums.EventStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record EventResponse(
        UUID eventId,
        String title,
        Integer totalSeats,
        UUID organizerId,
        BigDecimal price,
        String city,
        String description,
        String posterUrl,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        EventStatus status
) {
    public static EventResponse from (Event event){
        return new EventResponse(event.getId(),event.getTitle(), event.getTotalSeats(),event.getOrganizer().getId(), event.getPrice(), event.getCity(),
                event.getDescription(), event.getPosterUrl(), event.getStartsAt(),event.getEndsAt(),event.getStatus());
    }
}
