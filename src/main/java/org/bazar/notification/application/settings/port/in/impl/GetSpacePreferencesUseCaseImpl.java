package org.bazar.notification.application.settings.port.in.impl;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.settings.SpacePreference;
import org.bazar.notification.application.settings.port.in.GetSpacePreferencesUseCase;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.application.shared.port.out.CurrentUserProvider;
import org.bazar.notification.domain.membership.Membership;
import org.bazar.notification.domain.settings.NotificationLevel;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetSpacePreferencesUseCaseImpl implements GetSpacePreferencesUseCase {

    private final MembershipRepositoryPort membershipRepositoryPort;
    private final SpaceSettingsRepositoryPort spaceSettingsRepositoryPort;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional(readOnly = true)
    public List<SpacePreference> execute() {
        UUID userId = currentUserProvider.id();
        Map<Long, NotificationLevel> levels = spaceSettingsRepositoryPort.findAllByUserId(userId).stream()
                .collect(Collectors.toMap(SpaceSettings::spaceId, SpaceSettings::level));
        return membershipRepositoryPort.findAllActiveByUserId(userId).stream()
                .map(Membership::spaceId)
                .sorted(Comparator.naturalOrder())
                .map(spaceId -> new SpacePreference(spaceId,
                        levels.getOrDefault(spaceId, NotificationLevel.DEFAULT)))
                .toList();
    }
}
