package org.bazar.notification.adapter.outbound.membership.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.membership.port.out.PendingMembershipEventRepositoryPort;
import org.bazar.notification.domain.membership.PendingMembershipEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PendingMembershipEventRepositoryAdapter implements PendingMembershipEventRepositoryPort {

    private final PendingMembershipEventEntityRepository pendingMembershipEventEntityRepository;
    private final PendingMembershipEventPersistenceMapper pendingMembershipEventPersistenceMapper;

    @Override
    public void saveIfNewer(PendingMembershipEvent event) {
        pendingMembershipEventEntityRepository.upsertIfNewer(event.spaceId(), event.userId(), event.change().name(),
                event.updatedAt(), event.changedByUserId(), event.createdAt());
    }

    @Override
    public List<PendingMembershipEvent> findResolvable(int limit) {
        return pendingMembershipEventEntityRepository.findResolvable(limit).stream()
                .map(pendingMembershipEventPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(PendingMembershipEvent event) {
        pendingMembershipEventEntityRepository.deleteIfUnchanged(event.spaceId(), event.userId(), event.updatedAt());
    }

    @Override
    public int deleteCreatedBefore(Instant threshold) {
        return pendingMembershipEventEntityRepository.deleteCreatedBefore(threshold);
    }
}
