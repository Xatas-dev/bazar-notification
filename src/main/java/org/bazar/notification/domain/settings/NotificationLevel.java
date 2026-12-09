package org.bazar.notification.domain.settings;

/** Which notifications of a space a user receives. Later: MENTIONS. */
public enum NotificationLevel {
    ALL,
    NONE;

    /** Level of a space the user has no settings for. */
    public static final NotificationLevel DEFAULT = ALL;
}
