package org.bazar.notification.adapter.outbound.settings.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SpaceSettingsRepositoryAdapter implements SpaceSettingsRepositoryPort {

    private final SpaceSettingsEntityRepository spaceSettingsEntityRepository;
    private final SpaceSettingsPersistenceMapper spaceSettingsPersistenceMapper;

    @Override
    public List<SpaceSettings> findAllByUserId(UUID userId) {
        return spaceSettingsEntityRepository.findAllByUserId(userId).stream()
                .map(spaceSettingsPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<SpaceSettings> findAllBySpaceId(long spaceId) {
        return spaceSettingsEntityRepository.findAllBySpaceId(spaceId).stream()
                .map(spaceSettingsPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public SpaceSettings save(SpaceSettings settings) {
        spaceSettingsEntityRepository.upsert(settings.userId(), settings.spaceId(),
                spaceSettingsPersistenceMapper.toColumn(settings.level()), settings.updatedAt());
        return settings;
    }

    @Override
    public void deleteBySpaceIdAndUserId(long spaceId, UUID userId) {
        spaceSettingsEntityRepository.deleteBySpaceIdAndUserId(spaceId, userId);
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
