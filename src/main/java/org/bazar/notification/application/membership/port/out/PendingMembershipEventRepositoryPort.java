package org.bazar.notification.application.membership.port.out;

import org.bazar.notification.domain.membership.PendingMembershipEvent;

import java.time.Instant;
import java.util.List;

public interface PendingMembershipEventRepositoryPort {

    void saveIfNewer(PendingMembershipEvent event);

    List<PendingMembershipEvent> findResolvable(int limit);

    void delete(PendingMembershipEvent event);

    int deleteCreatedBefore(Instant threshold);
}
