package org.bazar.notification.domain.push;

import java.util.UUID;

public record Push(UUID recipientId, PushBody body) {

    public static Push addedToSpace(UUID userId, String spaceName, String spaceUrl) {
        return new Push(userId, new PushBody(spaceName, "Вас добавили в пространство", null, spaceUrl));
    }

    public static Push removedFromSpace(UUID userId, String spaceName, String spacesUrl) {
        return new Push(userId, new PushBody(spaceName, "Вас удалили из пространства", null, spacesUrl));
    }
}
