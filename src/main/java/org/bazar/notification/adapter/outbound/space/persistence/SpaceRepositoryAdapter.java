package org.bazar.notification.adapter.outbound.space.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.domain.space.Space;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SpaceRepositoryAdapter implements SpaceRepositoryPort {

    private final SpaceCopyEntityRepository spaceCopyEntityRepository;

    @Override
    public void lock(long spaceId) {
        spaceCopyEntityRepository.lock(spaceId);
    }

    @Override
    public Optional<Space> findById(long spaceId) {
        return spaceCopyEntityRepository.findById(spaceId).map(SpacePersistenceMapper::toDomain);
    }

    @Override
    public Space save(Space space) {
        spaceCopyEntityRepository.upsert(space.spaceId(), space.name(), space.avatarUrl(), space.updatedAt());
        return space;
    }

    @Override
    public void deleteById(long spaceId) {
        spaceCopyEntityRepository.deleteById(spaceId);
    }
}
