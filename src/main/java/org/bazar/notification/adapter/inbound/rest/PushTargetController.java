package org.bazar.notification.adapter.inbound.rest;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.inbound.rest.api.PushTargetControllerApi;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetRequest;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetResponse;
import org.bazar.notification.adapter.inbound.rest.dto.VapidPublicKeyResponse;
import org.bazar.notification.application.push.command.DeletePushTargetCommand;
import org.bazar.notification.application.push.port.in.DeletePushTargetUseCase;
import org.bazar.notification.application.push.port.in.GetVapidPublicKeyUseCase;
import org.bazar.notification.application.push.port.in.RegisterPushTargetUseCase;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PushTargetController implements PushTargetControllerApi {

    private final GetVapidPublicKeyUseCase getVapidPublicKeyUseCase;
    private final RegisterPushTargetUseCase registerPushTargetUseCase;
    private final DeletePushTargetUseCase deletePushTargetUseCase;
    private final PushTargetDtoMapper pushTargetDtoMapper;

    @Override
    public VapidPublicKeyResponse getVapidPublicKey() {
        return new VapidPublicKeyResponse(getVapidPublicKeyUseCase.execute());
    }

    @Override
    public PushTargetResponse upsertPushTarget(PushTargetRequest request, String userAgent) {
        return pushTargetDtoMapper.toResponse(
                registerPushTargetUseCase.execute(pushTargetDtoMapper.toCommand(request, userAgent)));
    }

    @Override
    public void deletePushTarget(String endpoint) {
        deletePushTargetUseCase.execute(new DeletePushTargetCommand(endpoint));
    }
}
