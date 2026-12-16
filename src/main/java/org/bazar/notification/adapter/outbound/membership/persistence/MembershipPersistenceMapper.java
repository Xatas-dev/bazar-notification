package org.bazar.notification.adapter.outbound.membership.persistence;

import org.bazar.notification.domain.membership.Membership;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface MembershipPersistenceMapper {

    @Mapping(target = "spaceId", source = "id.spaceId")
    @Mapping(target = "userId", source = "id.userId")
    @Mapping(target = "deleted", source = "isDeleted")
    Membership toDomain(MembershipCopyEntity entity);
}
