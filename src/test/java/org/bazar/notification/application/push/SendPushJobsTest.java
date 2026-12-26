package org.bazar.notification.application.push;

import org.bazar.notification.BaseIntegrationTest;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntityRepository;
import org.bazar.notification.application.push.port.in.SendPushJobsUseCase;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.application.push.port.out.PushSendResult;
import org.bazar.notification.application.push.port.out.TargetedPush;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.domain.push.PushTarget;
import org.bazar.notification.utils.PushTargetCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SendPushJobsTest extends BaseIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID OTHER_USER_ID = UUID.fromString("6f1c2d3e-4b5a-4c7d-8e9f-0a1b2c3d4e5f");
    private static final String PHONE = "https://fcm.googleapis.com/fcm/send/phone";
    private static final String LAPTOP = "https://updates.push.services.mozilla.com/wpush/v2/laptop";
    private static final PushBody BODY =
            new PushBody("Aidar in Hikes", "Who is going?", "space-7-chat", "/s/7/chat", "https://bazar.test/avatars/7.png");

    @Autowired
    private SendPushJobsUseCase sendPushJobsUseCase;
    @Autowired
    private PushNotifierPort pushNotifierPort;
    @Autowired
    private PushTargetCreator pushTargetCreator;
    @Autowired
    private PushTargetEntityRepository pushTargetEntityRepository;
    @Autowired
    private JdbcClient jdbcClient;

    private final Map<Long, Function<PushTarget, PushSendResult>> answers = new HashMap<>();

    @BeforeEach
    void answerPushesInReverseOrder() {
        when(pushSenderPort.send(anyList())).thenAnswer(invocation -> {
            List<TargetedPush> pushes = invocation.getArgument(0);
            return pushes.stream()
                    .map(p -> answers.getOrDefault(p.target().id(), PushSendResult.Delivered::new).apply(p.target()))
                    .toList()
                    .reversed();
        });
    }

    @Test
    @DisplayName("Job is sent to every device of the user and deleted")
    void job_sentToAllDevices_andDeleted() {
        long phone = pushTargetCreator.create(USER_ID, PHONE).id();
        long laptop = pushTargetCreator.create(USER_ID, LAPTOP).id();
        pushTargetCreator.create(OTHER_USER_ID, "https://fcm.googleapis.com/fcm/send/other");
        enqueue();

        sendPushJobsUseCase.execute();

        List<TargetedPush> sent = sentPushes();
        assertThat(sent).extracting(p -> p.target().id()).containsExactlyInAnyOrder(phone, laptop);
        assertThat(sent).extracting(TargetedPush::body).containsOnly(BODY);
        assertThat(queueSize()).isZero();
    }

    @Test
    @DisplayName("404/410 deletes the push target, other devices are kept")
    void subscriptionGone_targetDeleted() {
        long phone = pushTargetCreator.create(USER_ID, PHONE).id();
        long laptop = pushTargetCreator.create(USER_ID, LAPTOP).id();
        enqueue();
        answers.put(laptop, target -> new PushSendResult.SubscriptionGone(target, 410));

        sendPushJobsUseCase.execute();

        assertThat(pushTargetEntityRepository.findById(laptop)).isEmpty();
        assertThat(pushTargetEntityRepository.findById(phone)).isPresent();
        assertThat(queueSize()).isZero();
    }

    @Test
    @DisplayName("Failed push deletes the job and keeps the device")
    void failed_jobDeleted_deviceKept() {
        long phone = pushTargetCreator.create(USER_ID, PHONE).id();
        enqueue();
        answers.put(phone, target -> new PushSendResult.Failed(target, 503, "unavailable"));

        sendPushJobsUseCase.execute();

        assertThat(queueSize()).isZero();
        assertThat(pushTargetEntityRepository.findById(phone)).isPresent();
    }

    @Test
    @DisplayName("Job of a user without devices is deleted without sending")
    void userWithoutDevices_deletedWithoutSending() {
        enqueue();

        sendPushJobsUseCase.execute();

        assertThat(sentPushes()).isEmpty();
        assertThat(queueSize()).isZero();
    }

    private void enqueue() {
        pushNotifierPort.push(new Push(USER_ID, BODY));
    }

    private List<TargetedPush> sentPushes() {
        ArgumentCaptor<List<TargetedPush>> pushes = ArgumentCaptor.captor();
        verify(pushSenderPort).send(pushes.capture());
        return pushes.getValue();
    }

    private long queueSize() {
        return jdbcClient.sql("select count(*) from push_job").query(Long.class).single();
    }
}
