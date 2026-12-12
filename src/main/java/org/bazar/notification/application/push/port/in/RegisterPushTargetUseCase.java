package org.bazar.notification.application.push.port.in;

import org.bazar.notification.application.push.command.RegisterPushTargetCommand;
import org.bazar.notification.domain.push.PushTarget;

public interface RegisterPushTargetUseCase {

    /**
     * Stores the subscription for the current user (upsert by endpoint). The client registers when the
     * subscription changed or a day passed, to catch silent rotations. A subscription stored for another user (the
     * account on the device changed) moves to the current user. Endpoints left after a rotation are removed when
     * the push service answers 404/410.
     *
     * @return the stored subscription
     */
    PushTarget execute(RegisterPushTargetCommand command);
}
