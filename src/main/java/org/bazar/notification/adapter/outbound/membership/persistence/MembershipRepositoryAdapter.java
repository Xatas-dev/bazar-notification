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
    private final MembershipPersistenceMapper membershipPersistenceMapper;

    @Override
    public Optional<Membership> findBySpaceIdAndUserId(long spaceId, UUID userId) {
        return membershipCopyEntityRepository.findById(new MembershipCopyId(spaceId, userId))
                .map(membershipPersistenceMapper::toDomain);
    }

    @Override
    public List<Membership> findAllByUserId(UUID userId) {
        return membershipCopyEntityRepository.findAllByUserId(userId).stream()
                .map(membershipPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Membership save(Membership membership) {
        membershipCopyEntityRepository.upsert(membership.spaceId(), membership.userId(), membership.updatedAt());
        return membership;
    }

    @Override
    public void deleteAllByUserId(UUID userId) {
        membershipCopyEntityRepository.deleteAllByUserId(userId);
    }
}
