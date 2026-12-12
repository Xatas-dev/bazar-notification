package org.bazar.notification.application.push.port.in;

import org.bazar.notification.application.push.command.DeletePushTargetCommand;

public interface DeletePushTargetUseCase {

    void execute(DeletePushTargetCommand command);
}
