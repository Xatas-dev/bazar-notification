package org.bazar.notification.domain.exception;

public abstract sealed class DomainException extends RuntimeException
        permits NotAuthenticatedException, PushServiceNotAllowedException, SpaceMemberNotFoundException, SpaceNotFoundException {

    protected DomainException(String message) {
        super(message);
    }
}
