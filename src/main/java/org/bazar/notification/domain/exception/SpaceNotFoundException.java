package org.bazar.notification.domain.exception;

import lombok.Getter;

@Getter
public final class SpaceNotFoundException extends DomainException {

    private final long spaceId;

    public SpaceNotFoundException(long spaceId) {
        super("Space " + spaceId + " not found");
        this.spaceId = spaceId;
    }
}
