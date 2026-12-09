package org.bazar.notification.adapter.outbound.settings.persistence;

import java.util.UUID;

/** Composite primary key of {@code space_settings}. */
public record SpaceSettingsId(
        UUID userId,
        Long spaceId
) {
}
