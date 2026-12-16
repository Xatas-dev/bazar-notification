package org.bazar.notification.application.space.port.in;

import org.bazar.notification.application.space.command.DeleteSpaceCommand;

public interface DeleteSpaceUseCase {

    void execute(DeleteSpaceCommand command);
}
