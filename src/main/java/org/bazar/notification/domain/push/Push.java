package org.bazar.notification.domain.push;

import org.bazar.notification.domain.space.Space;

import java.util.UUID;

public record Push(UUID recipientId, PushBody body) {

    public static Push chatMessage(UUID userId, Space space, String authorName, String authorAvatarUrl,
                                   String content, String messageUrl) {
        String author = authorName == null ? "Неизвестный пользователь" : authorName;
        String text = content == null || content.isBlank() ? "Новое сообщение" : content;
        return new Push(userId, new PushBody(space.name(), author + "\n" + text,
                "space-" + space.spaceId() + "-chat", messageUrl, authorAvatarUrl));
    }

    public static Push addedToSpace(UUID userId, Space space, String spaceUrl) {
        return new Push(userId, new PushBody(space.name(), "Вас добавили в спейс", null, spaceUrl,
                space.avatarUrl()));
    }

    public static Push removedFromSpace(UUID userId, Space space, String spacesUrl) {
        return new Push(userId, new PushBody(space.name(), "Вас удалили из спейса", null, spacesUrl,
                space.avatarUrl()));
    }
}
