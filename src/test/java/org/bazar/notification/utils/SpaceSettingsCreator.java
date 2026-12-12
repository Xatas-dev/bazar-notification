package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntity;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntityRepository;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsId;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SpaceSettingsCreator {

    private final SpaceSettingsEntityRepository spaceSettingsEntityRepository;

    public SpaceSettingsEntity create(UUID userId, long spaceId, String level) {
        return create(userId, spaceId, level, Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    public SpaceSettingsEntity create(UUID userId, long spaceId, String level, Instant updatedAt) {
        spaceSettingsEntityRepository.upsert(userId, spaceId, level, updatedAt);
        return new SpaceSettingsEntity(new SpaceSettingsId(userId, spaceId), level, updatedAt);
    }
}
