package org.bazar.notification.domain.exception;

public final class PushServiceNotAllowedException extends DomainException {

    public PushServiceNotAllowedException() {
        super("Push subscription endpoint is not a URL of a supported push service");
    }
}
