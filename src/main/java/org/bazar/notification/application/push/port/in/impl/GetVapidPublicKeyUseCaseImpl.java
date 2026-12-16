package org.bazar.notification.application.push.port.in.impl;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.in.GetVapidPublicKeyUseCase;
import org.bazar.notification.application.shared.port.out.AppConfigProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetVapidPublicKeyUseCaseImpl implements GetVapidPublicKeyUseCase {

    private final AppConfigProvider appConfigProvider;

    @Override
    public String execute() {
        return appConfigProvider.vapidPublicKey();
    }
}
