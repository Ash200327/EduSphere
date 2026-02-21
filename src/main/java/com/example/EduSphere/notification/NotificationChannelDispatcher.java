package com.example.EduSphere.notification;

import com.example.EduSphere.domain.model.AppUser;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class NotificationChannelDispatcher {

    private final Map<AlertChannel, NotificationChannelSender> senderMap;

    public NotificationChannelDispatcher(List<NotificationChannelSender> senders) {
        this.senderMap = new EnumMap<>(AlertChannel.class);
        senders.forEach(sender -> senderMap.put(sender.channel(), sender));
    }

    @Async("notificationExecutor")
    public void dispatch(AppUser user, String message, String entityId, List<AlertChannel> channels) {
        if (channels == null || channels.isEmpty()) {
            return;
        }

        channels.stream()
            .filter(channel -> channel != AlertChannel.IN_APP)
            .map(senderMap::get)
            .filter(java.util.Objects::nonNull)
            .forEach(sender -> sender.send(user, message, entityId));
    }
}
