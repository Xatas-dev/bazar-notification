package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntity;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyId;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipCreator {

    private final MembershipCopyEntityRepository membershipCopyEntityRepository;

    public MembershipCopyEntity create(long spaceId, UUID userId) {
        return create(spaceId, userId, Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    public MembershipCopyEntity create(long spaceId, UUID userId, Instant updatedAt) {
        membershipCopyEntityRepository.upsert(spaceId, userId, updatedAt);
        return new MembershipCopyEntity(new MembershipCopyId(spaceId, userId), updatedAt);
    }
}
