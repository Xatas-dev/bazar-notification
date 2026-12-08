package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/** {@code payload} holds the JSON text of the {@code jsonb} column; queries cast it on the way in and out. */
@Table("push_jobs")
public record PushJobEntity(
        @Id Long id,
        UUID userId,
        String dedupeKey,
        String payload,
        Instant createdAt,
        Instant updatedAt,
        Instant nextAttemptAt
) {
}
