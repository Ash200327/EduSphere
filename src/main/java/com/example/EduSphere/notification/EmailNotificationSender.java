package com.example.EduSphere.notification;

import com.example.EduSphere.domain.model.AppUser;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationSender implements NotificationChannelSender {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String fromAddress;

    public EmailNotificationSender(
        ObjectProvider<JavaMailSender> mailSenderProvider,
        @Value("${app.notification.email-from:no-reply@edusphere.local}") String fromAddress
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.fromAddress = fromAddress;
    }

    @Override
    public AlertChannel channel() {
        return AlertChannel.EMAIL;
    }

    @Override
    public void send(AppUser user, String message, String entityId) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            log.info("Email provider not configured; email alert simulated for user={} entity={}", user.getId(), entityId);
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromAddress);
        mail.setTo(user.getEmail());
        mail.setSubject("EduSphere Alert: " + Optional.ofNullable(entityId).orElse("General"));
        mail.setText(message);
        mailSender.send(mail);
    }
}
