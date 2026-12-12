package org.bazar.notification.adapter.outbound.settings.persistence;

import java.util.UUID;

public record SpaceSettingsId(
        UUID userId,
        Long spaceId
) {
}
