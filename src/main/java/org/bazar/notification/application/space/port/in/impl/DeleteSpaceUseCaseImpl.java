package org.bazar.notification.application.space.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.application.space.command.DeleteSpaceCommand;
import org.bazar.notification.application.space.port.in.DeleteSpaceUseCase;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteSpaceUseCaseImpl implements DeleteSpaceUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;
    private final MembershipRepositoryPort membershipRepositoryPort;
    private final SpaceSettingsRepositoryPort spaceSettingsRepositoryPort;

    @Override
    @Transactional
    public void execute(DeleteSpaceCommand command) {
        if (!spaceRepositoryPort.markDeletedIfNewer(command.spaceId(), command.updatedAt())) {
            log.debug("Space {} delete at {} is stale", command.spaceId(), command.updatedAt());
            return;
        }

        int members = membershipRepositoryPort.markAllDeletedBySpaceIdIfNewer(command.spaceId(),
                command.updatedAt());
        spaceSettingsRepositoryPort.deleteAllBySpaceId(command.spaceId());
        log.debug("Space {} deleted with {} memberships", command.spaceId(), members);
    }
}
