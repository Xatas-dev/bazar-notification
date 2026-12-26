package org.bazar.notification.application.membership.port.out;

import org.bazar.notification.domain.membership.Membership;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepositoryPort {

    Optional<Membership> findActive(long spaceId, UUID userId);

    List<Membership> findAllActiveByUserId(UUID userId);

    List<Membership> findAllActiveBySpaceId(long spaceId);

    Membership save(Membership membership);

    boolean saveIfNewer(Membership membership);

    int markAllDeletedBySpaceIdIfNewer(long spaceId, Instant updatedAt);

    void deleteAllByUserId(UUID userId);
}
