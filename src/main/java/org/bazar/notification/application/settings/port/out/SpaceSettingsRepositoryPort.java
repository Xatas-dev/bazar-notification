package org.bazar.notification.application.settings.port.out;

import org.bazar.notification.domain.settings.SpaceSettings;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpaceSettingsRepositoryPort {

    /** Empty means the user has default settings for the space. */
    Optional<SpaceSettings> findByUserIdAndSpaceId(UUID userId, long spaceId);

    List<SpaceSettings> findAllBySpaceId(long spaceId);

    /** Inserts the settings or overwrites the stored ones. */
    SpaceSettings save(SpaceSettings settings);

    void deleteByUserIdAndSpaceId(UUID userId, long spaceId);

    void deleteAllBySpaceId(long spaceId);

    void deleteAllByUserId(UUID userId);
}
