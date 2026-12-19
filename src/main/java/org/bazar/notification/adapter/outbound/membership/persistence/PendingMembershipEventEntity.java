package org.bazar.notification.adapter.outbound.membership.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("pending_membership_event")
public record PendingMembershipEventEntity(
        @Id @Embedded.Nullable MembershipCopyId id,
        String type,
        Instant updatedAt,
        UUID changedByUserId,
        Instant createdAt
) {
}
