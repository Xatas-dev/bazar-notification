package org.bazar.notification.application.settings.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.settings.SpacePreference;
import org.bazar.notification.application.settings.command.SetSpacePreferenceCommand;
import org.bazar.notification.application.settings.port.in.SetSpacePreferenceUseCase;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.application.shared.port.out.CurrentUserProvider;
import org.bazar.notification.domain.exception.SpaceMemberNotFoundException;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SetSpacePreferenceUseCaseImpl implements SetSpacePreferenceUseCase {

    private final MembershipRepositoryPort membershipRepositoryPort;
    private final SpaceSettingsRepositoryPort spaceSettingsRepositoryPort;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public SpacePreference execute(SetSpacePreferenceCommand command) {
        UUID userId = currentUserProvider.id();
        if (membershipRepositoryPort.findBySpaceIdAndUserId(command.spaceId(), userId).isEmpty()) {
            throw new SpaceMemberNotFoundException(command.spaceId(), userId);
        }
        SpaceSettings stored = spaceSettingsRepositoryPort.save(
                SpaceSettings.create(userId, command.spaceId(), command.level()));
        log.debug("Notification level of space {} set to {} for user {}", command.spaceId(), command.level(),
                userId);
        return new SpacePreference(stored.spaceId(), stored.level());
    }
}
