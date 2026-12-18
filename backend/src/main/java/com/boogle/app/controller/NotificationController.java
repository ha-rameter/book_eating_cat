package com.boogle.app.controller;

import com.boogle.app.dto.NotificationResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final AuthService authService;

    @GetMapping
    public List<NotificationResponse> getNotifications(HttpSession session) {
        return notificationService.findRecent(authService.requireLogin(session));
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(HttpSession session) {
        return Map.of("count", notificationService.countUnread(authService.requireLogin(session)));
    }

    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable Long id, HttpSession session) {
        notificationService.markRead(id, authService.requireLogin(session));
    }

    @PatchMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(HttpSession session) {
        notificationService.markAllRead(authService.requireLogin(session));
    }
}
