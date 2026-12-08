package org.bazar.notification.domain.push;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * A push to send to all devices of a user. One job per {@code (userId, dedupeKey)}, so the same notification
 * is never queued twice. The job is deleted once sent or expired.
 *
 * @param id            {@code null} until stored
 * @param createdAt     when the job was queued; it expires at {@code createdAt + ttl}
 * @param updatedAt     time of the last attempt or reschedule
 * @param nextAttemptAt when the job is due
 */
public record PushJob(
        Long id,
        UUID userId,
        String dedupeKey,
        PushPayload payload,
        Instant createdAt,
        Instant updatedAt,
        Instant nextAttemptAt
) {

    public static PushJob create(UUID userId, String dedupeKey, PushPayload payload, Instant now) {
        return new PushJob(null, userId, dedupeKey, payload, now, now, now);
    }

    public Instant expiresAt(Duration ttl) {
        return createdAt.plus(ttl);
    }

    public boolean isExpired(Instant now, Duration ttl) {
        return !now.isBefore(expiresAt(ttl));
    }

    public PushJob rescheduleAt(Instant nextAttemptAt, Instant now) {
        return new PushJob(id, userId, dedupeKey, payload, createdAt, now, nextAttemptAt);
    }
}
