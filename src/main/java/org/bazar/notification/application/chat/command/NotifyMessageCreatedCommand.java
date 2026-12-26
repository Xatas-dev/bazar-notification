package org.bazar.notification.application.chat.command;

import java.util.UUID;

/**
 * @param authorName      null if the source does not know it
 * @param authorAvatarUrl null if the author has no avatar or the source does not know it
 */
public record NotifyMessageCreatedCommand(
        long spaceId,
        long messageId,
        UUID authorId,
        String authorName,
        String authorAvatarUrl,
        String content
) {
}
