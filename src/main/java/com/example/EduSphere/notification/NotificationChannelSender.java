package com.example.EduSphere.notification;

import com.example.EduSphere.domain.model.AppUser;

public interface NotificationChannelSender {

    AlertChannel channel();

    void send(AppUser user, String message, String entityId);
}
