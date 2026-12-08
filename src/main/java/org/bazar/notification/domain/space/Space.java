package org.bazar.notification.domain.space;

import java.time.Instant;

/** Copy of a bazar-space space. {@code updatedAt} is the time of the last applied change. */
public record Space(long spaceId, String name, String avatarUrl, Instant updatedAt) {

    public static Space create(long spaceId, String name, String avatarUrl, Instant updatedAt) {
        return new Space(spaceId, name, avatarUrl, updatedAt);
    }

    /** Events may come out of order: a change applies only if it happened after the stored state. */
    public boolean isOlderThan(Instant changedAt) {
        return updatedAt.isBefore(changedAt);
    }
}
