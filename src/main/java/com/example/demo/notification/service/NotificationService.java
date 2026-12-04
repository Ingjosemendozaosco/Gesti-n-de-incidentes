package com.example.demo.notification.service;

import com.example.demo.notification.dto.NotificationView;
import com.example.demo.notification.entity.Notification;
import com.example.demo.notification.mapper.NotificationMapper;
import com.example.demo.notification.repository.NotificationRepository;
import com.example.demo.shared.domain.NotificationType;
import com.example.demo.team.entity.User;
import com.example.demo.team.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final UserService userService;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationMapper notificationMapper, UserService userService) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<NotificationView> latestForCurrentUser(int limit) {
        Long userId = userService.currentUser().getId();
        return notificationRepository.findTop8ByRecipientIdOrderByCreatedAtDesc(userId).stream()
                .limit(limit)
                .map(notificationMapper::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationView> allForCurrentUser() {
        Long userId = userService.currentUser().getId();
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId).stream()
                .map(notificationMapper::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadForCurrentUser() {
        return notificationRepository.countByRecipientIdAndReadFalse(userService.currentUser().getId());
    }

    @Transactional
    public void markAllReadForCurrentUser() {
        Long userId = userService.currentUser().getId();
        List<Notification> unread = notificationRepository.findByRecipientIdAndReadFalse(userId);
        unread.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public String open(Long id) {
        Long userId = userService.currentUser().getId();
        return notificationRepository.findById(id)
                .filter(notification -> notification.getRecipient() != null
                        && userId.equals(notification.getRecipient().getId()))
                .map(notification -> {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                    String link = notification.getLink();
                    return link == null || !link.startsWith("/") || link.startsWith("//")
                            ? "/notifications"
                            : link;
                }).orElse("/notifications");
    }

    /**
     * Respeta las preferencias del destinatario antes de guardar el aviso.
     * Los cambios de estado y comentarios siempre se entregan.
     */
    private boolean accepts(User recipient, NotificationType type) {
        if (recipient == null || type == null) {
            return true;
        }
        switch (type) {
            case SLA: return recipient.isPrefSla();
            case MENTION: return recipient.isPrefMentions();
            case ASSIGNMENT: return recipient.isPrefAssignments();
            default: return true;
        }
    }

    @Transactional
    public void create(User recipient, User actor, NotificationType type, String message, String link) {
        if (recipient == null || (actor != null && recipient.getId().equals(actor.getId()))
                || !accepts(recipient, type)) {
            return;
        }
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setActor(actor);
        notification.setType(type);
        notification.setMessage(message == null ? "" : (message.length() > 300 ? message.substring(0, 297) + "..." : message));
        notification.setLink(link);
        notification.setRead(false);
        notificationRepository.save(notification);
    }
}
