package org.bazar.notification.domain.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public final class SpaceMemberNotFoundException extends DomainException {

    private final long spaceId;
    private final UUID userId;

    public SpaceMemberNotFoundException(long spaceId, UUID userId) {
        super("User " + userId + " is not a member of space " + spaceId);
        this.spaceId = spaceId;
        this.userId = userId;
    }
}
