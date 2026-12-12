package org.bazar.notification.application.membership.port.out;

import org.bazar.notification.domain.membership.Membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepositoryPort {

    Optional<Membership> findBySpaceIdAndUserId(long spaceId, UUID userId);

    List<Membership> findAllByUserId(UUID userId);

    Membership save(Membership membership);

    void deleteAllByUserId(UUID userId);
}
