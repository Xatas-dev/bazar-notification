package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushTargetRepositoryPort;
import org.bazar.notification.domain.push.PushTarget;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PushTargetRepositoryAdapter implements PushTargetRepositoryPort {

    private final PushTargetEntityRepository pushTargetEntityRepository;
    private final PushTargetPersistenceMapper pushTargetPersistenceMapper;

    @Override
    public List<PushTarget> findAllByUserId(UUID userId) {
        return pushTargetEntityRepository.findAllByUserId(userId).stream()
                .map(pushTargetPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<PushTarget> findAllByUserIdIn(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        return pushTargetEntityRepository.findAllByUserIdIn(userIds).stream()
                .map(pushTargetPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public PushTarget save(PushTarget target) {
        return pushTargetPersistenceMapper.toDomain(
                pushTargetEntityRepository.save(pushTargetPersistenceMapper.toEntity(target)));
    }

    @Override
    public PushTarget upsertByEndpoint(PushTarget target) {
        return pushTargetPersistenceMapper.toDomain(
                pushTargetEntityRepository.upsertByEndpoint(pushTargetPersistenceMapper.toEntity(target)));
    }

    @Override
    public void deleteByUserIdAndEndpoint(UUID userId, String endpoint) {
        pushTargetEntityRepository.deleteByUserIdAndEndpoint(userId, endpoint);
    }

    @Override
    public void deleteById(long id) {
        pushTargetEntityRepository.deleteById(id);
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        pushTargetEntityRepository.deleteAllByUserId(userId);
    }
}
