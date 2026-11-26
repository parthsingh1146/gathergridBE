package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.AnnouncementCreateRequest;
import com.ps.gathergridbe.dto.AnnouncementResponse;
import com.ps.gathergridbe.entity.Announcement;
import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.AnnouncementRepository;
import com.ps.gathergridbe.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final EventRepository eventRepository;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            EventRepository eventRepository) {
        this.announcementRepository = announcementRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(
            AnnouncementCreateRequest request , User currentUser) {

        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Event not found"));
        validateEventOwnership(event, currentUser);
        Announcement announcement = new Announcement(
                request.title(), request.message(), event);

        return AnnouncementResponse.from(
                announcementRepository.save(announcement));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> allAnnouncements(UUID eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new EntityNotFoundException("Event not found");
        }

        return announcementRepository.findByEventId(eventId)
                .stream()
                .map(AnnouncementResponse::from)
                .toList();
    }

    @Transactional
    public AnnouncementResponse editAnnouncement(
            UUID announcementId, AnnouncementCreateRequest request , User currentUser) {

        Announcement announcement = announcementRepository
                .findById(announcementId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Announcement not found"));
        validateEventOwnership(announcement.getEvent(), currentUser);
        // Prevent moving an announcement to another event.
        if (!announcement.getEvent().getId().equals(request.eventId())) {
            throw new IllegalArgumentException(
                    "Announcement cannot be moved to another event");
        }

        announcement.setTitle(request.title());
        announcement.setMessage(request.message());

        return AnnouncementResponse.from(announcement);
    }

    @Transactional
    public void deleteAnnouncement(UUID announcementId , User currentUser) {
        Announcement announcement = announcementRepository
                .findById(announcementId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Announcement not found"));
        validateEventOwnership(announcement.getEvent(), currentUser);
        announcementRepository.delete(announcement);
    }

    private void validateEventOwnership(Event event, User currentUser) {
        boolean isEventOrganizer = event.getOrganizer().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;

        if (!isEventOrganizer && !isAdmin) {
            throw new AccessDeniedException(
                    "You do not have permission to manage announcements for this event");
        }
    }
}