package org.bazar.notification.adapter.outbound.membership.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.domain.membership.Membership;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipRepositoryAdapter implements MembershipRepositoryPort {

    private final MembershipCopyEntityRepository membershipCopyEntityRepository;

    @Override
    public Optional<Membership> findBySpaceIdAndUserId(long spaceId, UUID userId) {
        return membershipCopyEntityRepository.findById(new MembershipCopyId(spaceId, userId))
                .map(MembershipPersistenceMapper::toDomain);
    }

    @Override
    public List<Membership> findAllBySpaceId(long spaceId) {
        return membershipCopyEntityRepository.findAllBySpaceId(spaceId).stream()
                .map(MembershipPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Membership save(Membership membership) {
        membershipCopyEntityRepository.upsert(membership.spaceId(), membership.userId(), membership.updatedAt());
        return membership;
    }

    @Override
    public void deleteBySpaceIdAndUserId(long spaceId, UUID userId) {
        membershipCopyEntityRepository.deleteById(new MembershipCopyId(spaceId, userId));
    }

    @Override
    public void deleteAllBySpaceId(long spaceId) {
        membershipCopyEntityRepository.deleteAllBySpaceId(spaceId);
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        membershipCopyEntityRepository.deleteAllByUserId(userId);
    }
}
