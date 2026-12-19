package org.bazar.notification.application.push;

import org.bazar.notification.domain.push.Push;

import java.util.UUID;

public record PushJob(long id, UUID userId, Push push) {
}
