package org.bazar.notification.application.membership.port.out;

import org.bazar.notification.domain.membership.Membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepositoryPort {

    Optional<Membership> findBySpaceIdAndUserId(long spaceId, UUID userId);

    List<Membership> findAllBySpaceId(long spaceId);

    /** Inserts the membership or overwrites the stored one. */
    Membership save(Membership membership);

    void deleteBySpaceIdAndUserId(long spaceId, UUID userId);

    void deleteAllBySpaceId(long spaceId);

    void deleteAllByUserId(UUID userId);
}
