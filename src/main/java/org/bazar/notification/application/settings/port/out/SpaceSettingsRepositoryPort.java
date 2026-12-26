package org.bazar.notification.application.settings.port.out;

import org.bazar.notification.domain.settings.SpaceSettings;

import java.util.List;
import java.util.UUID;

public interface SpaceSettingsRepositoryPort {

    List<SpaceSettings> findAllByUserId(UUID userId);

    List<SpaceSettings> findAllBySpaceId(long spaceId);

    SpaceSettings save(SpaceSettings settings);

    void deleteBySpaceIdAndUserId(long spaceId, UUID userId);

    void deleteAllBySpaceId(long spaceId);

    void deleteAllByUserId(UUID userId);
}
