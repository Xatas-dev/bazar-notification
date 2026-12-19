package org.bazar.notification.application.push.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.push.PushJob;
import org.bazar.notification.application.push.port.in.SendPushJobsUseCase;
import org.bazar.notification.application.push.port.out.*;
import org.bazar.notification.application.shared.port.out.AppConfigProvider;
import org.bazar.notification.domain.push.PushTarget;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendPushJobsUseCaseImpl implements SendPushJobsUseCase {

    private final PushJobRepositoryPort pushJobRepositoryPort;
    private final PushTargetRepositoryPort pushTargetRepositoryPort;
    private final PushSenderPort pushSenderPort;
    private final AppConfigProvider appConfigProvider;

    @Override
    public void execute() {
        List<PushJob> jobs = pushJobRepositoryPort.lockNext(appConfigProvider.batchSize());
        if (jobs.isEmpty()) {
            return;
        }
        Map<UUID, List<PushTarget>> targetsByUser = pushTargetRepositoryPort
                .findAllByUserIdIn(jobs.stream().map(PushJob::userId).collect(Collectors.toSet())).stream()
                .collect(Collectors.groupingBy(PushTarget::userId));

        List<TargetedPush> pushes = jobs.stream()
                .flatMap(job -> targetsByUser.getOrDefault(job.userId(), List.of()).stream()
                        .map(target -> new TargetedPush(target, job.push())))
                .toList();
        pushSenderPort.send(pushes).forEach(this::handle);

        pushJobRepositoryPort.deleteAllByIdIn(jobs.stream().map(PushJob::id).toList());
    }

    private void handle(PushSendResult result) {
        PushTarget target = result.target();
        switch (result) {
            case PushSendResult.Delivered _ -> log.debug("Push delivered to push target {}", target.id());
            case PushSendResult.SubscriptionGone gone -> {
                pushTargetRepositoryPort.deleteById(target.id());
                log.info("Push target {} of user {} deleted: push service answered {}", target.id(),
                        target.userId(), gone.status());
            }
            case PushSendResult.Failed failed -> log.warn("Push not delivered to push target {} of user {}: {} {}",
                    target.id(), target.userId(), failed.status(), failed.reason());
        }
    }
}
