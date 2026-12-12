package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntity;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntityRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PushTargetCreator {

    private final PushTargetEntityRepository pushTargetEntityRepository;

    public PushTargetEntity create(UUID userId, String endpoint) {
        return create(userId, endpoint, Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    public PushTargetEntity create(UUID userId, String endpoint, Instant createdAt) {
        return pushTargetEntityRepository.save(new PushTargetEntity(
                null, userId, endpoint, "old-p256dh", "old-auth", "old-agent", createdAt, createdAt));
    }
}
