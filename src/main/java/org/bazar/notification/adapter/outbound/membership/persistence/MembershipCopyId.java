package org.bazar.notification.adapter.outbound.membership.persistence;

import java.util.UUID;

/** Composite primary key of {@code membership_copy}. */
public record MembershipCopyId(
        Long spaceId,
        UUID userId
) {
}
