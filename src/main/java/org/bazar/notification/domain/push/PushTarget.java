package org.bazar.notification.domain.push;

import org.bazar.notification.domain.shared.DateTimeHelper;

import java.time.Instant;
import java.util.UUID;

/**
 * A device's Web Push subscription.
 *
 * @param id            {@code null} until stored
 * @param endpoint      push service URL of the subscription
 * @param p256dh        public key of the subscription (encrypts the payload)
 * @param auth          auth secret of the subscription
 * @param lastSuccessAt time of the last successful delivery, {@code null} if none yet
 */
public record PushTarget(
        Long id,
        UUID userId,
        UUID deviceId,
        String endpoint,
        String p256dh,
        String auth,
        String userAgent,
        Instant createdAt,
        Instant lastSuccessAt
) {

    public static PushTarget create(UUID userId, UUID deviceId, String endpoint, String p256dh, String auth,
                                    String userAgent) {
        return new PushTarget(null, userId, deviceId, endpoint, p256dh, auth, userAgent, DateTimeHelper.now(), null);
    }

    public PushTarget deliverySucceeded(Instant at) {
        return new PushTarget(id, userId, deviceId, endpoint, p256dh, auth, userAgent, createdAt, at);
    }
}
