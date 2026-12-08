package org.bazar.notification.application.space.port.out;

import org.bazar.notification.domain.space.Space;

import java.util.Optional;

public interface SpaceRepositoryPort {

    /**
     * Locks the space until the current transaction ends, so changes of one space (from several topics, retries,
     * replicas) are applied one by one.
     */
    void lock(long spaceId);

    Optional<Space> findById(long spaceId);

    /** Inserts the space or overwrites the stored one. */
    Space save(Space space);

    /** Deletes only the space; its memberships are deleted separately ({@code MembershipRepositoryPort}). */
    void deleteById(long spaceId);
}
