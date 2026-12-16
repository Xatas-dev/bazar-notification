package org.bazar.notification.application.membership.port.in;

import org.bazar.notification.application.membership.command.RemoveMemberCommand;

public interface RemoveMemberUseCase {

    void execute(RemoveMemberCommand command);
}
