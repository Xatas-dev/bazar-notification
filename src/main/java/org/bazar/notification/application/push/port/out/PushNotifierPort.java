package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.Push;

import java.util.List;

public interface PushNotifierPort {

    void push(Push push);

    void pushAll(List<Push> pushes);
}
