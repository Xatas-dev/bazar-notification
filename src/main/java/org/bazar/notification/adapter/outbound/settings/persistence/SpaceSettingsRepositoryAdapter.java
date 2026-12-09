package org.bazar.notification.adapter.outbound.settings.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SpaceSettingsRepositoryAdapter implements SpaceSettingsRepositoryPort {

    private final SpaceSettingsEntityRepository spaceSettingsEntityRepository;

    @Override
    public Optional<SpaceSettings> findByUserIdAndSpaceId(UUID userId, long spaceId) {
        return spaceSettingsEntityRepository.findById(new SpaceSettingsId(userId, spaceId))
                .map(SpaceSettingsPersistenceMapper::toDomain);
    }

    @Override
    public List<SpaceSettings> findAllBySpaceId(long spaceId) {
        return spaceSettingsEntityRepository.findAllBySpaceId(spaceId).stream()
                .map(SpaceSettingsPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public SpaceSettings save(SpaceSettings settings) {
        spaceSettingsEntityRepository.upsert(settings.userId(), settings.spaceId(),
                SpaceSettingsPersistenceMapper.toColumn(settings.level()), settings.updatedAt());
        return settings;
    }

    @Override
    public void deleteByUserIdAndSpaceId(UUID userId, long spaceId) {
        spaceSettingsEntityRepository.deleteById(new SpaceSettingsId(userId, spaceId));
    }

    @Override
    public void deleteAllBySpaceId(long spaceId) {
        spaceSettingsEntityRepository.deleteAllBySpaceId(spaceId);
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        spaceSettingsEntityRepository.deleteAllByUserId(userId);
    }
}
