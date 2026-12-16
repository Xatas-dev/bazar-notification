package org.bazar.notification.application.user.port.in;

import org.bazar.notification.application.user.command.UpsertUserCommand;

public interface UpsertUserUseCase {

    void execute(UpsertUserCommand command);
}
