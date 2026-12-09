package org.bazar.notification.domain.push;

/** What the device shows: notification text, {@code tag} to group/replace notifications, {@code url} to open. */
public record PushPayload(String title, String body, String tag, String url) {
}
