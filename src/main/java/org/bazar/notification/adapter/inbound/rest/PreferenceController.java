package org.bazar.notification.adapter.inbound.rest;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.inbound.rest.api.PreferenceControllerApi;
import org.bazar.notification.adapter.inbound.rest.dto.PreferencesResponse;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceRequest;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceResponse;
import org.bazar.notification.application.settings.port.in.GetSpacePreferencesUseCase;
import org.bazar.notification.application.settings.port.in.SetSpacePreferenceUseCase;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PreferenceController implements PreferenceControllerApi {

    private final GetSpacePreferencesUseCase getSpacePreferencesUseCase;
    private final SetSpacePreferenceUseCase setSpacePreferenceUseCase;
    private final SpacePreferenceDtoMapper spacePreferenceDtoMapper;

    @Override
    public PreferencesResponse getPreferences() {
        return spacePreferenceDtoMapper.toPreferencesResponse(getSpacePreferencesUseCase.execute());
    }

    @Override
    public SpacePreferenceResponse putSpacePreference(Long spaceId, SpacePreferenceRequest request) {
        return spacePreferenceDtoMapper.toResponse(
                setSpacePreferenceUseCase.execute(spacePreferenceDtoMapper.toCommand(spaceId, request)));
    }
}
