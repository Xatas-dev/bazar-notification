package org.bazar.notification.adapter.outbound.membership.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.domain.membership.Membership;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipRepositoryAdapter implements MembershipRepositoryPort {

    private final MembershipCopyEntityRepository membershipCopyEntityRepository;
    private final MembershipPersistenceMapper membershipPersistenceMapper;

    @Override
    public Optional<Membership> findActive(long spaceId, UUID userId) {
        return membershipCopyEntityRepository.findActiveBySpaceIdAndUserIdJoiningSpace(spaceId, userId).map(membershipPersistenceMapper::toDomain);
    }

    @Override
    public List<Membership> findAllActiveByUserId(UUID userId) {
        return membershipCopyEntityRepository.findAllActiveByUserIdJoiningSpace(userId).stream()
                .map(membershipPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Membership> findAllActiveBySpaceId(long spaceId) {
        return membershipCopyEntityRepository.findAllActiveBySpaceIdJoiningSpace(spaceId).stream()
                .map(membershipPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Membership save(Membership membership) {
        membershipCopyEntityRepository.upsert(membership.spaceId(), membership.userId(), membership.updatedAt());
        return membership;
    }

    @Override
    public boolean saveIfNewer(Membership membership) {
        return membershipCopyEntityRepository.upsertIfNewer(membership.spaceId(), membership.userId(),
                membership.updatedAt(), membership.deleted()) > 0;
    }

    @Override
    public int markAllDeletedBySpaceIdIfNewer(long spaceId, Instant updatedAt) {
        return membershipCopyEntityRepository.markAllDeletedBySpaceIdIfNewer(spaceId, updatedAt);
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        membershipCopyEntityRepository.deleteAllByUserId(userId);
    }
}
