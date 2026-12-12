
package org.bazar.notification.adapter.outbound.security;

import org.bazar.notification.application.shared.port.out.CurrentUserProvider;
import org.bazar.notification.domain.exception.NotAuthenticatedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SpringCurrentUserProvider implements CurrentUserProvider {

    @Override
    public UUID id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new NotAuthenticatedException();
        }
        return parseUserId(jwt.getSubject()).orElseThrow(NotAuthenticatedException::new);
    }

    public static Optional<UUID> parseUserId(String subject) {
        if (subject == null) {
            return Optional.empty();
        }
        try {
            UUID userId = UUID.fromString(subject);
            return userId.toString().equalsIgnoreCase(subject) ? Optional.of(userId) : Optional.empty();
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
