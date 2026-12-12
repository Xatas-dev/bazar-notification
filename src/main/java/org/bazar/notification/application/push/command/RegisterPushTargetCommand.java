package org.bazar.notification.application.push.command;

public record RegisterPushTargetCommand(
        String endpoint,
        String p256dh,
        String auth,
        String userAgent
) {
}
