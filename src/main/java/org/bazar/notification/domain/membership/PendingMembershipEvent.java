package org.bazar.notification.domain.membership;

import org.bazar.notification.domain.shared.DateTimeHelper;

import java.time.Instant;
import java.util.UUID;

public record PendingMembershipEvent(
        long spaceId,
        UUID userId,
        MembershipChange change,
        Instant updatedAt,
        Instant createdAt
) {

    public static PendingMembershipEvent create(long spaceId, UUID userId, MembershipChange change, Instant updatedAt) {
        return new PendingMembershipEvent(spaceId, userId, change, updatedAt, DateTimeHelper.now());
    }
}
