package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, UUID> {

    List<Announcement> findByEventId(UUID eventId);
}
