package org.bazar.notification.adapter.inbound.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.inbound.rest.dto.DeletePushTargetRequest;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetRequest;
import org.bazar.notification.adapter.inbound.rest.dto.PushTargetResponse;
import org.bazar.notification.adapter.inbound.rest.dto.VapidPublicKeyResponse;
import org.bazar.notification.application.push.port.in.DeletePushTargetUseCase;
import org.bazar.notification.application.push.port.in.GetVapidPublicKeyUseCase;
import org.bazar.notification.application.push.port.in.RegisterPushTargetUseCase;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PushTargetController {

    private final GetVapidPublicKeyUseCase getVapidPublicKeyUseCase;
    private final RegisterPushTargetUseCase registerPushTargetUseCase;
    private final DeletePushTargetUseCase deletePushTargetUseCase;
    private final PushTargetDtoMapper pushTargetDtoMapper;

    @GetMapping("/v1/vapid-public-key")
    public VapidPublicKeyResponse getVapidPublicKey() {
        return new VapidPublicKeyResponse(getVapidPublicKeyUseCase.execute());
    }

    @PutMapping("/v1/push-targets")
    public PushTargetResponse upsertPushTarget(@RequestHeader(value = HttpHeaders.USER_AGENT, required = false)
                                               String userAgent,
                                               @Valid @RequestBody PushTargetRequest request) {
        return pushTargetDtoMapper.toResponse(
                registerPushTargetUseCase.execute(pushTargetDtoMapper.toCommand(request, userAgent)));
    }

    @DeleteMapping("/v1/push-targets")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePushTarget(@Valid @RequestBody DeletePushTargetRequest request) {
        deletePushTargetUseCase.execute(pushTargetDtoMapper.toCommand(request));
    }
}
