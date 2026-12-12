package org.bazar.notification.application.settings.port.out;

import org.bazar.notification.domain.settings.SpaceSettings;

import java.util.List;
import java.util.UUID;

public interface SpaceSettingsRepositoryPort {

    List<SpaceSettings> findAllByUserId(UUID userId);

    SpaceSettings save(SpaceSettings settings);

    void deleteAllByUserId(UUID userId);
}
