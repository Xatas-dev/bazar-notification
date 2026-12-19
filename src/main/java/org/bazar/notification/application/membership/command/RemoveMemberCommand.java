package org.bazar.notification.application.membership.command;

import java.time.Instant;
import java.util.UUID;

public record RemoveMemberCommand(
        long spaceId,
        UUID userId,
        Instant updatedAt,
        UUID removedByUserId
) {
}
