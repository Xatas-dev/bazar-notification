package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("push_target")
public record PushTargetEntity(
        @Id Long id,
        UUID userId,
        String endpoint,
        String p256dh,
        String auth,
        String userAgent,
        Instant createdAt,
        Instant updatedAt
) {
}
