package org.bazar.notification.application.space.command;

import java.time.Instant;

public record UpdateSpaceCommand(
        long spaceId,
        String name,
        String avatarUrl,
        Instant updatedAt
) {
}
