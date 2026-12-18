package com.boogle.app.dto;

import com.boogle.app.entity.Notification;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class NotificationResponse {
    private final Long id;
    private final String type;
    private final String message;
    private final String link;
    private final boolean read;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime createdAt;

    public NotificationResponse(Notification notification) {
        this.id = notification.getId();
        this.type = notification.getType();
        this.message = notification.getMessage();
        this.link = notification.getLink();
        this.read = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }
}
