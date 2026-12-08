package org.bazar.notification.adapter.outbound.user.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("user_copy")
public record UserCopyEntity(
        @Id UUID userId,
        String displayName,
        String avatarUrl,
        Instant updatedAt
) {
}
