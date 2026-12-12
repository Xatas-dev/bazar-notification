package org.bazar.notification.application.push.port.in.impl;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.in.GetVapidPublicKeyUseCase;
import org.bazar.notification.application.push.port.out.VapidKeyProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetVapidPublicKeyUseCaseImpl implements GetVapidPublicKeyUseCase {

    private final VapidKeyProvider vapidKeyProvider;

    @Override
    public String execute() {
        return vapidKeyProvider.publicKey();
    }
}
