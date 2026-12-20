package org.bazar.notification.adapter.inbound.rest.error;

import org.bazar.notification.adapter.inbound.rest.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;

public record HttpError(HttpStatus status, ApiErrorResponse body) {
}
