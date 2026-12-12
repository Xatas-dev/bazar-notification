package org.bazar.notification.adapter.outbound.settings.persistence;

import org.bazar.notification.domain.settings.NotificationLevel;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface SpaceSettingsPersistenceMapper {

    @Mapping(target = "userId", source = "id.userId")
    @Mapping(target = "spaceId", source = "id.spaceId")
    @Mapping(target = "changeLevel", ignore = true)
    SpaceSettings toDomain(SpaceSettingsEntity entity);

    default String toColumn(NotificationLevel level) {
        return level.name();
    }

    default NotificationLevel toLevel(String column) {
        return NotificationLevel.valueOf(column);
    }
}
