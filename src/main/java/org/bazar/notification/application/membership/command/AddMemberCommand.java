package org.bazar.notification.application.membership.command;

import java.time.Instant;
import java.util.UUID;

public record AddMemberCommand(
        long spaceId,
        UUID userId,
        Instant updatedAt,
        UUID addedByUserId
) {
}
