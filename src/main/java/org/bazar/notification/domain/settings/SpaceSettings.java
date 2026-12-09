package org.bazar.notification.domain.settings;

import org.bazar.notification.domain.shared.DateTimeHelper;

import java.time.Instant;
import java.util.UUID;

/**
 * A user's notification settings for one space. Absent settings mean {@link NotificationLevel#DEFAULT}.
 */
public record SpaceSettings(UUID userId, long spaceId, NotificationLevel level, Instant updatedAt) {

    public static SpaceSettings create(UUID userId, long spaceId, NotificationLevel level) {
        return new SpaceSettings(userId, spaceId, level, DateTimeHelper.now());
    }

    public SpaceSettings changeLevel(NotificationLevel newLevel) {
        return new SpaceSettings(userId, spaceId, newLevel, DateTimeHelper.now());
    }
}
