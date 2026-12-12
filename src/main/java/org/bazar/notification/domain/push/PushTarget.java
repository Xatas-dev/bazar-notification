package org.bazar.notification.domain.push;

import org.bazar.notification.domain.shared.DateTimeHelper;

import java.time.Instant;
import java.util.UUID;

public record PushTarget(
        Long id,
        UUID userId,
        String endpoint,
        String p256dh,
        String auth,
        String userAgent,
        Instant createdAt,
        Instant updatedAt
) {

    public static PushTarget create(UUID userId, String endpoint, String p256dh, String auth, String userAgent) {
        Instant now = DateTimeHelper.now();
        return new PushTarget(null, userId, endpoint, p256dh, auth, userAgent, now, now);
    }
}
