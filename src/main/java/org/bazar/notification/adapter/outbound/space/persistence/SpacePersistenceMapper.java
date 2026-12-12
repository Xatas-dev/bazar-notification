package org.bazar.notification.adapter.outbound.space.persistence;

import org.bazar.notification.domain.space.Space;
import org.mapstruct.Mapper;

@Mapper
interface SpacePersistenceMapper {

    Space toDomain(SpaceCopyEntity entity);
}
