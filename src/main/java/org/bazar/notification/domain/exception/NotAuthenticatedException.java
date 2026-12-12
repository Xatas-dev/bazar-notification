package org.bazar.notification.domain.exception;

public final class NotAuthenticatedException extends DomainException {

    public NotAuthenticatedException() {
        super("Not authenticated");
    }
}
