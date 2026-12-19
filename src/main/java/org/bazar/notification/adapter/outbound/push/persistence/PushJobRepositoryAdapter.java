package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.PushJob;
import org.bazar.notification.application.push.port.out.PushJobRepositoryPort;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.shared.DateTimeHelper;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
// serialized to/from jsonb with Jackson at runtime: register for native image
@RegisterReflectionForBinding(Push.class)
public class PushJobRepositoryAdapter implements PushJobRepositoryPort {

    private final PushJobEntityRepository pushJobEntityRepository;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @Override
    public boolean insertIfAbsent(UUID userId, String dedupeKey, Push push) {
        return pushJobEntityRepository.insertIfAbsent(userId, dedupeKey, objectMapper.writeValueAsString(push),
                DateTimeHelper.now()) > 0;
    }

    @Override
    public List<PushJob> lockNext(int limit) {
        Instant now = DateTimeHelper.now();
        return pushJobEntityRepository.lockNext(now, now.minus(appProperties.push().jobs().lockTimeout()), limit)
                .stream()
                .map(e -> new PushJob(e.id(), e.userId(), objectMapper.readValue(e.payload(), Push.class)))
                .toList();
    }

    @Override
    public void deleteAllByIdIn(Collection<Long> ids) {
        if (!ids.isEmpty()) {
            pushJobEntityRepository.deleteAllByIdIn(ids.toArray(Long[]::new));
        }
    }
}
