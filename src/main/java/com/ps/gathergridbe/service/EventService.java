
package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.EventCreateRequest;
import com.ps.gathergridbe.dto.EventResponse;
import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.EventStatus;
import com.ps.gathergridbe.repository.EventRepository;
import com.ps.gathergridbe.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventService(
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EventResponse createEvent(
            EventCreateRequest request, UUID organizerId) {
        User organizer = userRepository.findById(organizerId).orElseThrow(
                () -> new EntityNotFoundException("Organizer Not found"));
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new IllegalArgumentException(
                    "Event end time must be after start time");
        }
        Event event = new Event(request.title(),organizer, request.totalSeats(), request.price()
        ,request.city(), request.description(), request.posterUrl(),request.startsAt(),request.endsAt());
        event.setStatus(EventStatus.DRAFT);
        Event savedEvent = eventRepository.save(event);
        return EventResponse.from(savedEvent);
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(UUID id) {
        Event event = eventRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Event Not found"));
        return EventResponse.from(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByCity(String city) {
        return eventRepository.findByCityIgnoreCase(city)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByStatus(EventStatus status) {
        return eventRepository.findByStatus(status)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> searchEventsByTitle(String title) {
        return eventRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByOrganizer(UUID organizerId) {
        return eventRepository.findByOrganizerId(organizerId)
                .stream()
                .map(EventResponse::from)
                .toList();
    }
}

