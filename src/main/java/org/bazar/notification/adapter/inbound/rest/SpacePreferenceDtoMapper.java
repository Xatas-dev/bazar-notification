package org.bazar.notification.adapter.inbound.rest;

import org.bazar.notification.adapter.inbound.rest.dto.PreferencesResponse;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceRequest;
import org.bazar.notification.adapter.inbound.rest.dto.SpacePreferenceResponse;
import org.bazar.notification.application.settings.SpacePreference;
import org.bazar.notification.application.settings.command.SetSpacePreferenceCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
interface SpacePreferenceDtoMapper {

    @Mapping(target = "spaceId", source = "spaceId")
    @Mapping(target = "level", source = "request.level")
    SetSpacePreferenceCommand toCommand(long spaceId, SpacePreferenceRequest request);

    SpacePreferenceResponse toResponse(SpacePreference preference);

    List<SpacePreferenceResponse> toResponses(List<SpacePreference> preferences);

    default PreferencesResponse toPreferencesResponse(List<SpacePreference> preferences) {
        return new PreferencesResponse(toResponses(preferences));
    }
}
