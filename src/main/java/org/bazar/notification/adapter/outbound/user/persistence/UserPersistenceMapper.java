package org.bazar.notification.adapter.outbound.user.persistence;

import org.bazar.notification.domain.user.User;

final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    static User toDomain(UserCopyEntity entity) {
        return new User(entity.userId(), entity.displayName(), entity.avatarUrl(), entity.updatedAt());
    }
}
