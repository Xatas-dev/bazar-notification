package org.bazar.notification.application.user.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.user.command.UpsertUserCommand;
import org.bazar.notification.application.user.port.in.UpsertUserUseCase;
import org.bazar.notification.application.user.port.out.UserRepositoryPort;
import org.bazar.notification.domain.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class UpsertUserUseCaseImpl implements UpsertUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    @Transactional
    public void execute(UpsertUserCommand command) {
        userRepositoryPort.saveIfNewer(User.create(command.userId(), command.displayName(), command.avatarUrl(),
                command.updatedAt()));
        log.info("User {} saved", command.userId());
    }
}
