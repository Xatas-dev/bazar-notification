package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushJobRepositoryPort;
import org.bazar.notification.domain.push.PushJob;
import org.bazar.notification.domain.push.PushPayload;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
// serialized to/from jsonb with Jackson at runtime: register for native image
@RegisterReflectionForBinding(PushPayload.class)
public class PushJobRepositoryAdapter implements PushJobRepositoryPort {

    private final PushJobEntityRepository pushJobEntityRepository;
    private final ObjectMapper objectMapper;

    @Override
    public Optional<PushJob> insertIfAbsent(PushJob job) {
        return pushJobEntityRepository.insertIfAbsent(job.userId(), job.dedupeKey(),
                        objectMapper.writeValueAsString(job.payload()), job.createdAt(), job.updatedAt(),
                        job.nextAttemptAt())
                .map(id -> new PushJob(id, job.userId(), job.dedupeKey(), job.payload(), job.createdAt(),
                        job.updatedAt(), job.nextAttemptAt()));
    }

    @Override
    public List<PushJob> lockDue(Instant now, int limit) {
        return pushJobEntityRepository.lockDue(now, limit).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void reschedule(PushJob job) {
        if (job.id() == null) {
            throw new IllegalArgumentException("Job is not stored yet: " + job);
        }
        pushJobEntityRepository.reschedule(job.id(), job.updatedAt(), job.nextAttemptAt());
    }

    @Override
    public void deleteById(long id) {
        pushJobEntityRepository.deleteById(id);
    }

    @Override
    public int deleteCreatedBefore(Instant threshold) {
        return pushJobEntityRepository.deleteCreatedBefore(threshold);
    }

    private PushJob toDomain(PushJobEntity e) {
        return new PushJob(e.id(), e.userId(), e.dedupeKey(), objectMapper.readValue(e.payload(), PushPayload.class),
                e.createdAt(), e.updatedAt(), e.nextAttemptAt());
    }
}
