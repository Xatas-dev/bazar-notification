package org.bazar.notification.application.space.port.out;

import org.bazar.notification.domain.space.Space;

import java.time.Instant;

public interface SpaceRepositoryPort {

    boolean existsById(long spaceId);

    Space save(Space space);

    boolean saveIfNewer(Space space);

    boolean markDeletedIfNewer(long spaceId, Instant updatedAt);

    void deleteById(long spaceId);
}
