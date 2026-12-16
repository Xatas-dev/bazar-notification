package org.bazar.notification.adapter.outbound.space.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("space_copy")
public record SpaceCopyEntity(
        @Id Long spaceId,
        String name,
        String avatarUrl,
        Instant updatedAt,
        boolean isDeleted
) {
}
