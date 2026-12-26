package org.bazar.notification.application.chat.port.in;

import org.bazar.notification.application.chat.command.NotifyMessageCreatedCommand;

public interface NotifyMessageCreatedUseCase {

    void execute(NotifyMessageCreatedCommand command);
}
