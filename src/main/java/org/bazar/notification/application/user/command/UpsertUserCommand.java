package org.bazar.notification.application.user.command;

import java.time.Instant;
import java.util.UUID;

public record UpsertUserCommand(
        UUID userId,
        String displayName,
        String avatarUrl,
        Instant updatedAt
) {
}
