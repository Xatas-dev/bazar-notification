package org.bazar.notification.adapter.outbound.membership.persistence;

import org.bazar.notification.domain.membership.PendingMembershipEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface PendingMembershipEventPersistenceMapper {

    @Mapping(target = "spaceId", source = "id.spaceId")
    @Mapping(target = "userId", source = "id.userId")
    @Mapping(target = "change", source = "type")
    PendingMembershipEvent toDomain(PendingMembershipEventEntity entity);
}
