package org.bazar.notification.adapter.outbound.membership.persistence;

import org.bazar.notification.domain.membership.Membership;

final class MembershipPersistenceMapper {

    private MembershipPersistenceMapper() {
    }

    static Membership toDomain(MembershipCopyEntity entity) {
        return new Membership(entity.id().spaceId(), entity.id().userId(), entity.updatedAt());
    }
}
