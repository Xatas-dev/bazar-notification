package org.bazar.notification.application.space.port.in;

import org.bazar.notification.application.space.command.UpdateSpaceCommand;

public interface UpdateSpaceUseCase {

    void execute(UpdateSpaceCommand command);
}
