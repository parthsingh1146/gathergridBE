package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.EventResourceCreateRequest;
import com.ps.gathergridbe.dto.EventResourceResponse;
import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.EventResource;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.ResourceType;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.EventRepository;
import com.ps.gathergridbe.repository.EventResourceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EventResourceService {

    private final EventResourceRepository eventResourceRepository;
    private final EventRepository eventRepository;

    public EventResourceService(
            EventResourceRepository eventResourceRepository,
            EventRepository eventRepository) {
        this.eventResourceRepository = eventResourceRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public EventResourceResponse createResource(
            EventResourceCreateRequest request, User currentUser) {

        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Event not found"));

        validateEventOwnership(event, currentUser);

        EventResource resource = new EventResource(
                request.title(),
                request.sourceUrl(),
                event,
                request.resourceType()
        );

        return EventResourceResponse.from(
                eventResourceRepository.save(resource));
    }

    @Transactional(readOnly = true)
    public List<EventResourceResponse> getResourcesByEvent(UUID eventId) {

        if (!eventRepository.existsById(eventId)) {
            throw new EntityNotFoundException("Event not found");
        }

        return eventResourceRepository.findByEventId(eventId)
                .stream()
                .map(EventResourceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResourceResponse> getResourcesByType(
            UUID eventId, ResourceType type) {

        if (!eventRepository.existsById(eventId)) {
            throw new EntityNotFoundException("Event not found");
        }

        return eventResourceRepository
                .findByEventIdAndResourceType(eventId, type)
                .stream()
                .map(EventResourceResponse::from)
                .toList();
    }

    @Transactional
    public EventResourceResponse editResource(
            UUID resourceId, EventResourceCreateRequest request, User currentUser) {

        EventResource resource = eventResourceRepository.findById(resourceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Resource not found"));

        validateEventOwnership(resource.getEvent(), currentUser);

        if (!resource.getEvent().getId().equals(request.eventId())) {
            throw new IllegalArgumentException(
                    "Cannot assign resource to another event");
        }

        resource.setTitle(request.title());
        resource.setSourceUrl(request.sourceUrl());
        resource.setResourceType(request.resourceType());

        return EventResourceResponse.from(resource);
    }

    @Transactional
    public void deleteResource(UUID resourceId, User currentUser) {

        EventResource resource = eventResourceRepository.findById(resourceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Resource not found"));

        validateEventOwnership(resource.getEvent(), currentUser);

        eventResourceRepository.delete(resource);
    }

    private void validateEventOwnership(Event event, User currentUser) {
        boolean isEventOrganizer = event.getOrganizer().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;

        if (!isEventOrganizer && !isAdmin) {
            throw new AccessDeniedException(
                    "You do not have permission to manage resources for this event");
        }
    }
}
