package com.boogle.app.service;

import com.boogle.app.dto.NotificationResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.entity.Notification;
import com.boogle.app.exception.ForbiddenException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.FollowRepository;
import com.boogle.app.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final FollowRepository followRepository;

    @Transactional
    public void send(Member receiver, Member actor, String type, String message, String link) {
        if (receiver == null || receiver.isDeleted()) return;
        if (actor != null && receiver.getId().equals(actor.getId())) return;
        notificationRepository.save(new Notification(receiver, type, message, link));
    }

    @Transactional
    public void sendToFollowers(Member author, String type, String message, String link) {
        for (Member follower : followRepository.findFollowers(author.getId())) {
            send(follower, author, type, message, link);
        }
    }

    @Transactional
    public void sendToAdmins(Member actor, String type, String message, String link) {
        for (Member admin : notificationRepository.findAdmins()) {
            send(admin, actor, type, message, link);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findRecent(Member member) {
        return notificationRepository.findTop30ByReceiverIdOrderByCreatedAtDescIdDesc(member.getId()).stream()
                .map(NotificationResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(Member member) {
        return notificationRepository.countByReceiverIdAndReadFalse(member.getId());
    }

    @Transactional
    public void markRead(Long id, Member member) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("알림을 찾을 수 없어요."));
        if (!notification.getReceiver().getId().equals(member.getId())) {
            throw new ForbiddenException("내 알림만 읽음 처리할 수 있어요.");
        }
        notification.setRead(true);
    }

    @Transactional
    public void markAllRead(Member member) {
        notificationRepository.markAllRead(member.getId());
    }

    public static String shorten(String text) {
        if (text == null) return "";
        return text.length() > 30 ? text.substring(0, 30) + "..." : text;
    }
}
