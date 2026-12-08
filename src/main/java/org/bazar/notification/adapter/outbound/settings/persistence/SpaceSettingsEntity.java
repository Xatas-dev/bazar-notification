package org.bazar.notification.adapter.outbound.settings.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

/** {@code level} as stored: {@code 'all'} or {@code 'none'}. */
@Table("space_settings")
public record SpaceSettingsEntity(
        @Id @Embedded.Nullable SpaceSettingsId id,
        String level,
        Instant updatedAt
) {
}
