package org.bazar.notification.adapter.outbound.space.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.domain.space.Space;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class SpaceRepositoryAdapter implements SpaceRepositoryPort {

    private final SpaceCopyEntityRepository spaceCopyEntityRepository;

    @Override
    public boolean existsById(long spaceId) {
        return spaceCopyEntityRepository.existsById(spaceId);
    }

    @Override
    public Space save(Space space) {
        spaceCopyEntityRepository.upsert(space.spaceId(), space.name(), space.avatarUrl(), space.updatedAt());
        return space;
    }

    @Override
    public boolean saveIfNewer(Space space) {
        return spaceCopyEntityRepository.upsertIfNewer(space.spaceId(), space.name(), space.avatarUrl(),
                space.updatedAt()) > 0;
    }

    @Override
    public boolean markDeletedIfNewer(long spaceId, Instant updatedAt) {
        return spaceCopyEntityRepository.markDeletedIfNewer(spaceId, updatedAt) > 0;
    }

    @Override
    public void deleteById(long spaceId) {
        spaceCopyEntityRepository.deleteById(spaceId);
    }
}
