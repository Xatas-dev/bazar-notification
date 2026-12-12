package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("push_job")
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
