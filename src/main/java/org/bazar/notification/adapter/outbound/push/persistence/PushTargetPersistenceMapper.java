package org.bazar.notification.adapter.outbound.push.persistence;

import org.bazar.notification.domain.push.PushTarget;
import org.mapstruct.Mapper;

@Mapper
interface PushTargetPersistenceMapper {

    PushTarget toDomain(PushTargetEntity entity);

    PushTargetEntity toEntity(PushTarget target);
}
