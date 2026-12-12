package org.bazar.notification.adapter.inbound.rest.error;

import org.bazar.notification.domain.exception.*;
import org.springframework.http.HttpStatus;

public final class DomainExceptionMapper {

    static final ApiErrorResponse NOT_AUTHENTICATED =
            new ApiErrorResponse("NOT_AUTHENTICATED", "Пользователь не вошел в акк");

    private DomainExceptionMapper() {
    }

    public static HttpError toHttpError(DomainException exception) {
        return switch (exception) {
            case NotAuthenticatedException _ -> new HttpError(HttpStatus.UNAUTHORIZED, NOT_AUTHENTICATED);
            case SpaceNotFoundException _ -> httpError(HttpStatus.NOT_FOUND, "SPACE_NOT_FOUND", "Спейс не найден");
            case PushServiceNotAllowedException _ ->
                    httpError(HttpStatus.BAD_REQUEST, "PUSH_SERVICE_NOT_ALLOWED", "Неподдерживаемый push-сервис");
            case SpaceMemberNotFoundException spaceMemberNotFoundException ->
                    httpError(HttpStatus.NOT_FOUND, "USER_NOT_MEMBER", "Пользователь не явлвяется участником спейса");
        };
    }

    private static HttpError httpError(HttpStatus status, String code, String message) {
        return new HttpError(status, new ApiErrorResponse(code, message));
    }
}
