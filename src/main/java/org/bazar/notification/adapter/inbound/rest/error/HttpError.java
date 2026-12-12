package org.bazar.notification.adapter.inbound.rest.error;

import org.springframework.http.HttpStatus;

public record HttpError(HttpStatus status, ApiErrorResponse body) {
}
