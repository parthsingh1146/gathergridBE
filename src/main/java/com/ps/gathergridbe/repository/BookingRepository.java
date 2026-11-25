package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.Booking;
import com.ps.gathergridbe.enums.BookingStatus;
import com.ps.gathergridbe.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByEventId(UUID eventId);
    List<Booking> findByUserId(UUID userId);
    boolean existsByUserIdAndEventIdAndStatus(UUID userId , UUID eventId, BookingStatus status);

    long countByEventIdAndStatus(UUID eventId , BookingStatus status);
}
