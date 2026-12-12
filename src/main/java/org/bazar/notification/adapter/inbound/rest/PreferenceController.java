package org.bazar.notification.adapter.inbound.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.inbound.rest.dto.PreferencesResponse;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceRequest;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceResponse;
import org.bazar.notification.application.settings.port.in.GetSpacePreferencesUseCase;
import org.bazar.notification.application.settings.port.in.SetSpacePreferenceUseCase;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PreferenceController {

    private final GetSpacePreferencesUseCase getSpacePreferencesUseCase;
    private final SetSpacePreferenceUseCase setSpacePreferenceUseCase;
    private final SpacePreferenceDtoMapper spacePreferenceDtoMapper;

    @GetMapping("/v1/preferences")
    public PreferencesResponse getPreferences() {
        return spacePreferenceDtoMapper.toPreferencesResponse(getSpacePreferencesUseCase.execute());
    }

    @PutMapping("/v1/preferences/spaces/{spaceId}")
    public SpacePreferenceResponse putSpacePreference(@PathVariable long spaceId,
                                                      @Valid @RequestBody SpacePreferenceRequest request) {
        return spacePreferenceDtoMapper.toResponse(
                setSpacePreferenceUseCase.execute(spacePreferenceDtoMapper.toCommand(spaceId, request)));
    }
}
