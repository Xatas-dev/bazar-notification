package org.bazar.notification.adapter.outbound.membership.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("membership_copy")
public record MembershipCopyEntity(
        @Id @Embedded.Nullable MembershipCopyId id,
        Instant updatedAt,
        boolean isDeleted
) {
}
