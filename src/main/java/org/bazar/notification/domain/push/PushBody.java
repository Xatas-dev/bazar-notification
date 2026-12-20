package org.bazar.notification.domain.push;

/**
 * Payload the service worker shows as a notification.
 *
 * @param icon absolute URL of the image shown beside the text, null to use the app icon
 */
public record PushBody(String title, String body, String tag, String url, String icon) {
}
