package org.bazar.notification.application.space.port.out;

import org.bazar.notification.domain.space.Space;

import java.time.Instant;
import java.util.Optional;

public interface SpaceRepositoryPort {

    boolean existsById(long spaceId);

    Optional<Space> findById(long spaceId);

    Space save(Space space);

    boolean saveIfNewer(Space space);

    boolean markDeletedIfNewer(long spaceId, Instant updatedAt);

    void deleteById(long spaceId);
}
