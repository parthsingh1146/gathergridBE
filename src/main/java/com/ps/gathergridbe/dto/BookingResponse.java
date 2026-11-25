package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.Booking;
import com.ps.gathergridbe.enums.BookingStatus;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse (
        UUID bookingId,
        UUID userId,
        UUID eventId,
        BookingStatus status,
        Instant bookedAt
) {
    public static BookingResponse from (Booking booking){
        return new BookingResponse(booking.getId(),booking.getUser().getId(),booking.getEvent().getId()
                ,booking.getStatus(),booking.getBookedAt());
    }
}
