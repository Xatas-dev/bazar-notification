package org.bazar.notification.adapter.outbound.user.persistence;

import org.bazar.notification.domain.user.User;
import org.mapstruct.Mapper;

@Mapper
interface UserPersistenceMapper {

    User toDomain(UserCopyEntity entity);
}
