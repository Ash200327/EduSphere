package com.example.EduSphere.service;

import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.enums.NotificationCategory;
import com.example.EduSphere.domain.model.Notification;
import com.example.EduSphere.notification.AlertChannel;
import com.example.EduSphere.notification.NotificationChannelDispatcher;
import com.example.EduSphere.repository.AppUserRepository;
import com.example.EduSphere.repository.NotificationRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository appUserRepository;
    private final NotificationChannelDispatcher notificationChannelDispatcher;
    private final AuditService auditService;

    public NotificationService(
        NotificationRepository notificationRepository,
        AppUserRepository appUserRepository,
        NotificationChannelDispatcher notificationChannelDispatcher,
        AuditService auditService
    ) {
        this.notificationRepository = notificationRepository;
        this.appUserRepository = appUserRepository;
        this.notificationChannelDispatcher = notificationChannelDispatcher;
        this.auditService = auditService;
    }

    @Transactional
    public Notification send(
        UUID userId,
        String entityId,
        String message,
        NotificationCategory category,
        List<AlertChannel> channels,
        String actorEmail
    ) {
        var user = appUserRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setEntityId(entityId);
        notification.setMessage(message);
        notification.setCategory(category);

        Notification saved = notificationRepository.save(notification);
        notificationChannelDispatcher.dispatch(user, message, entityId, channels);
        auditService.log(actorEmail, "SEND_NOTIFICATION", "notifications/" + saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> getRecentForUser(UUID userId) {
        return notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }
}
