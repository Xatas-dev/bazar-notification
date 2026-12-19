package org.bazar.notification.application.push.port.out;

import java.util.List;

public interface PushSenderPort {

    List<PushSendResult> send(List<TargetedPush> pushes);
}
