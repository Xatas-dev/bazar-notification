package org.bazar.notification.application.space.port.out;

import org.bazar.notification.domain.space.Space;

public interface SpaceRepositoryPort {

    Space save(Space space);

    void deleteById(long spaceId);
}
