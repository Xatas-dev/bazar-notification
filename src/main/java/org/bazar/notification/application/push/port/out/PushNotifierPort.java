package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.Push;

public interface PushNotifierPort {

    void push(Push push);
}
