package org.bazar.notification.application.settings;

import org.bazar.notification.domain.settings.NotificationLevel;

public record SpacePreference(long spaceId, NotificationLevel level) {
}
