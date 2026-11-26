package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.EventResponse;
import com.ps.gathergridbe.dto.UserResponse;
import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.EventStatus;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.EventRepository;
import com.ps.gathergridbe.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public AdminService(UserRepository userRepository, EventRepository eventRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public UserResponse promoteToOrganizer(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (user.getRole() == UserRole.ADMIN) {
            throw new IllegalArgumentException("Cannot change role of an ADMIN");
        }

        if (user.getRole() == UserRole.ORGANIZER) {
            throw new IllegalArgumentException("User is already an ORGANIZER");
        }

        user.setRole(UserRole.ORGANIZER);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getPendingEvents() {
        return eventRepository.findByStatus(EventStatus.DRAFT)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional
    public EventResponse approveEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException(
                    "Only DRAFT events can be approved. Current status: " + event.getStatus());
        }

        event.setStatus(EventStatus.APPROVED);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public EventResponse rejectEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException(
                    "Only DRAFT events can be rejected. Current status: " + event.getStatus());
        }

        event.setStatus(EventStatus.REJECTED);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public EventResponse cancelEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + eventId));

        if (event.getStatus() == EventStatus.CANCELED || event.getStatus() == EventStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Cannot cancel an event with status: " + event.getStatus());
        }

        event.setStatus(EventStatus.CANCELED);
        return EventResponse.from(eventRepository.save(event));
    }
}