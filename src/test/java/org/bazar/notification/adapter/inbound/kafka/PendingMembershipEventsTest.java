package org.bazar.notification.adapter.inbound.kafka;

import org.bazar.notification.KafkaIntegrationTest;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceEvent;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceMembershipEvent;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntity;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyId;
import org.bazar.notification.adapter.outbound.membership.persistence.PendingMembershipEventEntityRepository;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.bazar.notification.application.membership.port.in.ResolvePendingMembershipEventsUseCase;
import org.bazar.notification.utils.KafkaEventSender;
import org.bazar.notification.utils.PushJobReader;
import org.bazar.notification.utils.SpaceCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.bazar.notification.utils.AwaitUtils.awaitAsserted;

class PendingMembershipEventsTest extends KafkaIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID ADMIN_ID = UUID.fromString("9b2f4c1a-7d3e-4f5a-8b6c-1d2e3f4a5b6c");
    private static final Instant T1 = Instant.parse("2026-12-14T10:00:00.000001Z");
    private static final Instant T2 = Instant.parse("2026-12-14T11:00:00.000002Z");
    private static final Instant T3 = Instant.parse("2026-12-14T12:00:00.000003Z");

    @Autowired
    private KafkaEventSender kafkaEventSender;
    @Autowired
    private ResolvePendingMembershipEventsUseCase resolvePendingMembershipEventsUseCase;
    @Autowired
    private SpaceCopyEntityRepository spaceRepository;
    @Autowired
    private MembershipCopyEntityRepository membershipRepository;
    @Autowired
    private PendingMembershipEventEntityRepository pendingMembershipRepo;
    @Autowired
    private SpaceCreator spaceCreator;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private PushJobReader pushJobReader;

    @Test
    @DisplayName("MEMBER_ADDED before the first space UPDATE is pending until the job applies it")
    void memberAdded_beforeFirstSpaceUpdate_isPending_thenAppliedByJob() {
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitAsserted(() -> assertThat(
                pendingMembershipRepo.findById(new MembershipCopyId(1L, USER_ID)))
                .hasValueSatisfying(pending -> assertThat(pending.type()).isEqualTo("ADDED")));

        assertThat(membershipRepository.findById(new MembershipCopyId(1L, USER_ID))).isEmpty();

        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "Garden", null));
        awaitAsserted(() -> assertThat(spaceRepository.findById(1L)).isPresent());
        assertThat(membershipRepository.findById(new MembershipCopyId(1L, USER_ID))).isEmpty();

        resolvePendingMembershipEventsUseCase.execute();

        assertThat(membershipRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(new MembershipCopyEntity(new MembershipCopyId(1L, USER_ID), T1, false));
        assertThat(pendingMembershipRepo.findAll()).isEmpty();
        assertThat(pushJobReader.findAll()).singleElement().satisfies(queued -> {
            assertThat(queued.recipientId()).isEqualTo(USER_ID);
            assertThat(queued.body().title()).isEqualTo("Garden");
        });
    }

    @Test
    @DisplayName("Job drops a pending event older than the stored membership")
    void pendingEvent_olderThanStoredMembership_isRejectedByJob() {
        pendingMembershipRepo.upsertIfNewer(1, USER_ID, "ADDED", T1, ADMIN_ID, T1);
        spaceCreator.create(1, T1);
        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));
        awaitAsserted(() -> assertThat(membershipRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .isPresent());

        resolvePendingMembershipEventsUseCase.execute();

        assertThat(membershipRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(new MembershipCopyEntity(new MembershipCopyId(1L, USER_ID), T2, true));
        assertThat(pendingMembershipRepo.findAll()).isEmpty();
    }

    @Test
    @DisplayName("Job applies a pending event of a space deleted before its first UPDATE")
    void job_appliesPendingEventOfSpaceDeletedBeforeItsFirstUpdate() {
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));
        awaitAsserted(() -> assertThat(pendingMembershipRepo.findAll()).hasSize(1));
        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T2));
        awaitAsserted(() -> assertThat(spaceRepository.findById(1L)).isPresent());

        resolvePendingMembershipEventsUseCase.execute();

        assertThat(pendingMembershipRepo.findAll()).isEmpty();
        assertThat(membershipRepository.findActiveBySpaceIdAndUserIdJoiningSpace(1, USER_ID)).isEmpty();
    }

    @Test
    @DisplayName("Job drops expired events of spaces with no row and keeps fresh ones")
    void job_dropsExpiredEventOfSpaceWithNoRow_keepsNotExpired() {
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));
        awaitAsserted(() -> assertThat(pendingMembershipRepo.findAll()).hasSize(1));
        jdbcClient.sql("update pending_membership_event set created_at = now() - interval '1 day'").update();
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(2L, USER_ID, T1, ADMIN_ID));
        awaitAsserted(() -> assertThat(pendingMembershipRepo.findAll()).hasSize(2));

        resolvePendingMembershipEventsUseCase.execute();

        assertThat(pendingMembershipRepo.findAll())
                .extracting(pending -> pending.id().spaceId()).containsExactly(2L);
    }
}
