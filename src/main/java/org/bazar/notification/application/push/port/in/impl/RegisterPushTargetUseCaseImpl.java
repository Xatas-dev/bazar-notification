package org.bazar.notification.application.push.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.push.command.RegisterPushTargetCommand;
import org.bazar.notification.application.push.port.in.RegisterPushTargetUseCase;
import org.bazar.notification.application.push.port.out.PushServiceHostValidator;
import org.bazar.notification.application.push.port.out.PushTargetRepositoryPort;
import org.bazar.notification.application.shared.port.out.CurrentUserProvider;
import org.bazar.notification.domain.exception.PushServiceNotAllowedException;
import org.bazar.notification.domain.push.PushTarget;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterPushTargetUseCaseImpl implements RegisterPushTargetUseCase {

    private final PushTargetRepositoryPort pushTargetRepositoryPort;
    private final CurrentUserProvider currentUserProvider;
    private final PushServiceHostValidator pushServiceHostValidator;

    @Override
    @Transactional
    public PushTarget execute(RegisterPushTargetCommand command) {
        UUID userId = currentUserProvider.id();
        if (!pushServiceHostValidator.isAllowed(command.endpoint())) {
            throw new PushServiceNotAllowedException();
        }
        PushTarget stored = pushTargetRepositoryPort.upsertByEndpoint(PushTarget.create(userId, command.endpoint(),
                command.p256dh(), command.auth(), command.userAgent()));
        log.info("Push target {} registered for user {}", stored.id(), userId);
        return stored;
    }
}
