package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushTargetRepositoryPort;
import org.bazar.notification.domain.push.PushTarget;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PushTargetRepositoryAdapter implements PushTargetRepositoryPort {

    private final PushTargetEntityRepository pushTargetEntityRepository;

    @Override
    public Optional<PushTarget> findByDeviceId(UUID deviceId) {
        return pushTargetEntityRepository.findByDeviceId(deviceId).map(PushTargetPersistenceMapper::toDomain);
    }

    @Override
    public List<PushTarget> findAllByUserId(UUID userId) {
        return pushTargetEntityRepository.findAllByUserId(userId).stream()
                .map(PushTargetPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<PushTarget> findAllByUserIds(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        return pushTargetEntityRepository.findAllByUserIdIn(userIds).stream()
                .map(PushTargetPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public PushTarget save(PushTarget target) {
        return PushTargetPersistenceMapper.toDomain(
                pushTargetEntityRepository.save(PushTargetPersistenceMapper.toEntity(target)));
    }

    @Override
    public void deleteById(long id) {
        pushTargetEntityRepository.deleteById(id);
    }

    @Override
    public void deleteByEndpoint(String endpoint) {
        pushTargetEntityRepository.deleteByEndpoint(endpoint);
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        pushTargetEntityRepository.deleteAllByUserId(userId);
    }
}
