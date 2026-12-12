package org.bazar.notification.application.push.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.push.command.DeletePushTargetCommand;
import org.bazar.notification.application.push.port.in.DeletePushTargetUseCase;
import org.bazar.notification.application.push.port.out.PushTargetRepositoryPort;
import org.bazar.notification.application.shared.port.out.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeletePushTargetUseCaseImpl implements DeletePushTargetUseCase {

    private final PushTargetRepositoryPort pushTargetRepositoryPort;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public void execute(DeletePushTargetCommand command) {
        UUID userId = currentUserProvider.id();
        pushTargetRepositoryPort.deleteByUserIdAndEndpoint(userId, command.endpoint());
        log.info("Push target deleted for user {}", userId);
    }
}
