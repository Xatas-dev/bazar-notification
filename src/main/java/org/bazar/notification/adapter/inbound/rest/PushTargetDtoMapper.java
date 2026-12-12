package org.bazar.notification.adapter.inbound.rest;

import org.bazar.notification.adapter.inbound.rest.dto.DeletePushTargetRequest;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetRequest;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetResponse;
import org.bazar.notification.application.push.command.DeletePushTargetCommand;
import org.bazar.notification.application.push.command.RegisterPushTargetCommand;
import org.bazar.notification.domain.push.PushTarget;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface PushTargetDtoMapper {

    @Mapping(target = "endpoint", source = "request.endpoint")
    @Mapping(target = "p256dh", source = "request.keys.p256dh")
    @Mapping(target = "auth", source = "request.keys.auth")
    @Mapping(target = "userAgent", source = "userAgent")
    RegisterPushTargetCommand toCommand(PushTargetRequest request, String userAgent);

    DeletePushTargetCommand toCommand(DeletePushTargetRequest request);

    PushTargetResponse toResponse(PushTarget target);
}
