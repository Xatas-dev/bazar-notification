package org.bazar.notification.application.membership.port.in;

import org.bazar.notification.application.membership.command.AddMemberCommand;

public interface AddMemberUseCase {

    void execute(AddMemberCommand command);
}
