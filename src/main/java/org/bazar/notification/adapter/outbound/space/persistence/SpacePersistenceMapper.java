package org.bazar.notification.adapter.outbound.space.persistence;

import org.bazar.notification.domain.space.Space;

final class SpacePersistenceMapper {

    private SpacePersistenceMapper() {
    }

    static Space toDomain(SpaceCopyEntity entity) {
        return new Space(entity.spaceId(), entity.name(), entity.avatarUrl(), entity.updatedAt());
    }
}
