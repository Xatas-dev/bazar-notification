package org.bazar.notification.application.push.port.out;

import org.bazar.notification.application.push.PushJob;
import org.bazar.notification.domain.push.Push;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PushJobRepositoryPort {

    boolean insertIfAbsent(UUID userId, String dedupeKey, Push push);

    List<PushJob> lockNext(int limit);

    void deleteAllByIdIn(Collection<Long> ids);
}
