package com.example.EduSphere.service;

import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.enums.NotificationCategory;
import com.example.EduSphere.domain.model.Notification;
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

    public NotificationService(NotificationRepository notificationRepository, AppUserRepository appUserRepository) {
        this.notificationRepository = notificationRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public Notification send(UUID userId, String entityId, String message, NotificationCategory category) {
        var user = appUserRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setEntityId(entityId);
        notification.setMessage(message);
        notification.setCategory(category);

        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getRecentForUser(UUID userId) {
        return notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }
}
