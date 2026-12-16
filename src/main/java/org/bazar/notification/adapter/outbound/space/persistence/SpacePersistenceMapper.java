package org.bazar.notification.adapter.outbound.space.persistence;

import org.bazar.notification.domain.space.Space;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface SpacePersistenceMapper {

    @Mapping(target = "deleted", source = "isDeleted")
    Space toDomain(SpaceCopyEntity entity);
}
