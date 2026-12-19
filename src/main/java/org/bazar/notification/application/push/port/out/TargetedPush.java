package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.domain.push.PushTarget;

public record TargetedPush(PushTarget target, PushBody body) {
}
