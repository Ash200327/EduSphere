package com.example.EduSphere.api.v1;

import com.example.EduSphere.domain.enums.NotificationCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record NotificationRequest(
    @NotNull UUID userId,
    @NotBlank String entityId,
    @NotBlank String message,
    @NotNull NotificationCategory category
) {
}
