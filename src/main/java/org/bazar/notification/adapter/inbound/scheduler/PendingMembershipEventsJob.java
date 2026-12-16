package org.bazar.notification.adapter.inbound.scheduler;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.membership.port.in.ResolvePendingMembershipEventsUseCase;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PendingMembershipEventsJob {

    private final ResolvePendingMembershipEventsUseCase resolvePendingMembershipEventsUseCase;
    private final AppProperties appProperties;

    @Scheduled(fixedDelayString = "${app.jobs.pending-membership.sweep-interval}")
    public void run() {
        if (!isEnabled()) {
            return;
        }
        resolvePendingMembershipEventsUseCase.execute();
    }

    private boolean isEnabled() {
        return appProperties.jobs().pendingMembership().enabled();
    }
}
