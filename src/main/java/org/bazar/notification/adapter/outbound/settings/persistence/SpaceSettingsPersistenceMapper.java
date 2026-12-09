package org.bazar.notification.adapter.outbound.settings.persistence;

import org.bazar.notification.domain.settings.NotificationLevel;
import org.bazar.notification.domain.settings.SpaceSettings;

import java.util.Locale;

final class SpaceSettingsPersistenceMapper {

    private SpaceSettingsPersistenceMapper() {
    }

    static SpaceSettings toDomain(SpaceSettingsEntity entity) {
        return new SpaceSettings(entity.id().userId(), entity.id().spaceId(), toLevel(entity.level()),
                entity.updatedAt());
    }

    static String toColumn(NotificationLevel level) {
        return level.name().toLowerCase(Locale.ROOT);
    }

    private static NotificationLevel toLevel(String column) {
        return NotificationLevel.valueOf(column.toUpperCase(Locale.ROOT));
    }
}
