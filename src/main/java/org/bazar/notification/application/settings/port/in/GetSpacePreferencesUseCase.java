package org.bazar.notification.application.settings.port.in;

import org.bazar.notification.application.settings.SpacePreference;

import java.util.List;

public interface GetSpacePreferencesUseCase {

    List<SpacePreference> execute();
}
