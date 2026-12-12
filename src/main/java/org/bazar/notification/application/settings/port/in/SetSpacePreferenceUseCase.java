package org.bazar.notification.application.settings.port.in;

import org.bazar.notification.application.settings.SpacePreference;
import org.bazar.notification.application.settings.command.SetSpacePreferenceCommand;

public interface SetSpacePreferenceUseCase {

    SpacePreference execute(SetSpacePreferenceCommand command);
}
