package com.example.EduSphere.notification;

import com.example.EduSphere.domain.model.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationSender implements NotificationChannelSender {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    @Override
    public AlertChannel channel() {
        return AlertChannel.SMS;
    }

    @Override
    public void send(AppUser user, String message, String entityId) {
        // Placeholder SMS integration hook (Twilio/AWS SNS/etc.)
        log.info("SMS alert queued for user={} phone={} entity={} message={}", user.getId(), user.getPhone(), entityId, message);
    }
}
