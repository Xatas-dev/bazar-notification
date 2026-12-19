package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.PushJob;
import org.bazar.notification.application.push.port.out.PushJobRepositoryPort;
import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.domain.shared.DateTimeHelper;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding(PushBody.class)
public class PushJobRepositoryAdapter implements PushJobRepositoryPort {

    private final PushJobEntityRepository pushJobEntityRepository;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @Override
    public List<PushJob> lockNext(int limit) {
        Instant now = DateTimeHelper.now();
        return pushJobEntityRepository.lockNext(now, now.minus(appProperties.push().jobs().lockTimeout()), limit)
                .stream()
                .map(e -> new PushJob(e.id(), e.userId(), objectMapper.readValue(e.payload(), PushBody.class)))
                .toList();
    }

    @Override
    public void deleteAllByIdIn(Collection<Long> ids) {
        if (!ids.isEmpty()) {
            pushJobEntityRepository.deleteAllByIdIn(ids.toArray(Long[]::new));
        }
    }
}
