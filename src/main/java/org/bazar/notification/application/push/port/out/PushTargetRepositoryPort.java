package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.PushTarget;

import java.util.List;
import java.util.UUID;

public interface PushTargetRepositoryPort {

    List<PushTarget> findAllByUserId(UUID userId);

    PushTarget save(PushTarget target);

    PushTarget upsertByEndpoint(PushTarget target);

    void deleteByUserIdAndEndpoint(UUID userId, String endpoint);

    void deleteById(long id);

    void deleteAllByUserId(UUID userId);
}
