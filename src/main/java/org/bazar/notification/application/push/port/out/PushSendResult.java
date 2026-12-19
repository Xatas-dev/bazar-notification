package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.PushTarget;

public sealed interface PushSendResult {

    PushTarget target();

    record Delivered(PushTarget target) implements PushSendResult {
    }

    record SubscriptionGone(PushTarget target, int status) implements PushSendResult {
    }

    record Failed(PushTarget target, int status, String reason) implements PushSendResult {
    }
}
