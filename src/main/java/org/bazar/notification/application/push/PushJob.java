package org.bazar.notification.application.push;

import org.bazar.notification.domain.push.PushBody;

import java.util.UUID;

public record PushJob(long id, UUID userId, PushBody body) {
}
