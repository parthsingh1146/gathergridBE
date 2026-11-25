package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.Announcement;

import java.time.Instant;
import java.util.UUID;

public record AnnouncementResponse(
        UUID id , UUID eventId , String title , String message,
        Instant createdAt
) {
    public static AnnouncementResponse from (Announcement announcement){
        return new AnnouncementResponse(announcement.getId(), announcement.getEvent().getId() ,
                announcement.getTitle(), announcement.getMessage(),
                announcement.getCreatedAt());
    }
}
