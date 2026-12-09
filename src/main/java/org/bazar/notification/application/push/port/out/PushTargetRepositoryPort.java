package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.PushTarget;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PushTargetRepositoryPort {

    Optional<PushTarget> findByDeviceId(UUID deviceId);

    List<PushTarget> findAllByUserId(UUID userId);

    List<PushTarget> findAllByUserIds(Collection<UUID> userIds);

    /** Inserts a new target ({@code id == null}) or updates the stored one; returns it with its id. */
    PushTarget save(PushTarget target);

    void deleteById(long id);

    /** For subscriptions the push service reports as gone (HTTP 404/410). */
    void deleteByEndpoint(String endpoint);

    void deleteAllByUserId(UUID userId);
}
