package org.bazar.notification.application.push.port.out;

import org.bazar.notification.application.push.PushJob;

import java.util.Collection;
import java.util.List;

public interface PushJobRepositoryPort {

    List<PushJob> lockNext(int limit);

    void deleteAllByIdIn(Collection<Long> ids);
}
