package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntity;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyId;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipCreator {

    private final MembershipCopyEntityRepository membershipCopyEntityRepository;
    private final SpaceCopyEntityRepository spaceCopyEntityRepository;

    public MembershipCopyEntity create(long spaceId, UUID userId) {
        return create(spaceId, userId, Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    public MembershipCopyEntity create(long spaceId, UUID userId, Instant updatedAt) {
        if (!spaceCopyEntityRepository.existsById(spaceId)) {
            spaceCopyEntityRepository.upsert(spaceId, "Space " + spaceId, "https://bazar.test/avatars/" + spaceId + ".png", updatedAt);
        }
        membershipCopyEntityRepository.upsert(spaceId, userId, updatedAt);
        return new MembershipCopyEntity(new MembershipCopyId(spaceId, userId), updatedAt, false);
    }
}
