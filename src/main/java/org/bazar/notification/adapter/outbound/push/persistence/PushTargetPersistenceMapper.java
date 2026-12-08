package org.bazar.notification.adapter.outbound.push.persistence;

import org.bazar.notification.domain.push.PushTarget;

final class PushTargetPersistenceMapper {

    private PushTargetPersistenceMapper() {
    }

    static PushTarget toDomain(PushTargetEntity e) {
        return new PushTarget(e.id(), e.userId(), e.deviceId(), e.endpoint(), e.p256dh(), e.auth(), e.userAgent(),
                e.createdAt(), e.lastSuccessAt());
    }

    static PushTargetEntity toEntity(PushTarget t) {
        return new PushTargetEntity(t.id(), t.userId(), t.deviceId(), t.endpoint(), t.p256dh(), t.auth(),
                t.userAgent(), t.createdAt(), t.lastSuccessAt());
    }
}
