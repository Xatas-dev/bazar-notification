package org.bazar.notification.adapter.inbound.scheduler;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.in.SendPushJobsUseCase;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PushSenderJob {

    private final SendPushJobsUseCase sendPushJobsUseCase;
    private final AppProperties appProperties;

    @Scheduled(fixedDelayString = "${app.jobs.push-sender.interval}")
    public void run() {
        if (!isEnabled()) {
            return;
        }
        sendPushJobsUseCase.execute();
    }

    private boolean isEnabled() {
        return appProperties.jobs().pushSender().enabled();
    }
}
