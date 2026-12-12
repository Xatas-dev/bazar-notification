package org.bazar.notification.application.settings.command;

import org.bazar.notification.domain.settings.NotificationLevel;

public record SetSpacePreferenceCommand(long spaceId, NotificationLevel level) {
}
