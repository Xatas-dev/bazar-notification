package org.bazar.notification.domain.user;

import java.time.Instant;
import java.util.UUID;

/** Copy of a bazar-persona user: what notifications need to show who did something. */
public record User(UUID userId, String displayName, String avatarUrl, Instant updatedAt) {

    public static User create(UUID userId, String displayName, String avatarUrl, Instant updatedAt) {
        return new User(userId, displayName, avatarUrl, updatedAt);
    }

    /** Events may come out of order: a change applies only if it happened after the stored state. */
    public boolean isOlderThan(Instant changedAt) {
        return updatedAt.isBefore(changedAt);
    }
}
