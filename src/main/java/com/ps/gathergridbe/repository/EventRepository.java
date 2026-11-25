package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByTitleContainingIgnoreCase(String title);

    List<Event> findByStatus(EventStatus status);

    List<Event> findByCityIgnoreCase(String city);

    List<Event> findByOrganizerId(UUID organizerId);
}
