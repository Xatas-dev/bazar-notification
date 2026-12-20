package org.bazar.notification.domain.push;

import org.bazar.notification.domain.space.Space;

import java.util.UUID;

public record Push(UUID recipientId, PushBody body) {

    public static Push addedToSpace(UUID userId, Space space, String spaceUrl) {
        return new Push(userId, new PushBody(space.name(), "Вас добавили в пространство", null, spaceUrl,
                space.avatarUrl()));
    }

    public static Push removedFromSpace(UUID userId, Space space, String spacesUrl) {
        return new Push(userId, new PushBody(space.name(), "Вас удалили из пространства", null, spacesUrl,
                space.avatarUrl()));
    }
}
