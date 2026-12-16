package org.bazar.notification.application.space.command;

import java.time.Instant;

public record DeleteSpaceCommand(
        long spaceId,
        Instant updatedAt
) {
}
