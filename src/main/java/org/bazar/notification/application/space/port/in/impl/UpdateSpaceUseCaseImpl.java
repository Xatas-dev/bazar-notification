package org.bazar.notification.application.space.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.space.command.UpdateSpaceCommand;
import org.bazar.notification.application.space.port.in.UpdateSpaceUseCase;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.domain.space.Space;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateSpaceUseCaseImpl implements UpdateSpaceUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;

    @Override
    @Transactional
    public void execute(UpdateSpaceCommand command) {
        spaceRepositoryPort.saveIfNewer(Space.create(command.spaceId(), command.name(), command.avatarUrl(),
                command.updatedAt()));
    }
}
