package org.bazar.notification.adapter.inbound.kafka;

import org.bazar.notification.KafkaIntegrationTest;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceEvent;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntity;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyId;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntityRepository;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntity;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.bazar.notification.utils.KafkaEventSender;
import org.bazar.notification.utils.MembershipCreator;
import org.bazar.notification.utils.SpaceCreator;
import org.bazar.notification.utils.SpaceSettingsCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.bazar.notification.utils.AwaitUtils.awaitAsserted;
import static org.bazar.notification.utils.AwaitUtils.awaitStable;

class SpaceEventsConsumerTest extends KafkaIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID OTHER_USER_ID = UUID.fromString("6f1c2d3e-4b5a-4c7d-8e9f-0a1b2c3d4e5f");
    private static final Instant T1 = Instant.parse("2026-12-14T10:00:00.000001Z");
    private static final Instant T2 = Instant.parse("2026-12-14T11:00:00.000002Z");
    private static final Instant T3 = Instant.parse("2026-12-14T12:00:00.000003Z");

    @Autowired
    private KafkaEventSender kafkaEventSender;
    @Autowired
    private SpaceCopyEntityRepository spaceCopyEntityRepository;
    @Autowired
    private MembershipCopyEntityRepository membershipCopyEntityRepository;
    @Autowired
    private SpaceSettingsEntityRepository spaceSettingsEntityRepository;
    @Autowired
    private SpaceCreator spaceCreator;
    @Autowired
    private MembershipCreator membershipCreator;
    @Autowired
    private SpaceSettingsCreator spaceSettingsCreator;

    @Test
    @DisplayName("UPDATE of an unknown space stores it")
    void spaceUpdate_unknownSpace_storesIt() {
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "gucci Garden", null));

        awaitAsserted(() -> assertThat(spaceCopyEntityRepository.findById(1L))
                .contains(new SpaceCopyEntity(1L, "gucci Garden", null, T1, false)));
    }

    @Test
    @DisplayName("Newer UPDATE overwrites the space, an older one is ignored")
    void spaceUpdate_newer_overwrites_stale_isIgnored() {
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "Garden", null));
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T3, "Orchard", "https://cdn/a.png"));
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T2, "Stale", null));

        awaitStable(() -> assertThat(spaceCopyEntityRepository.findById(1L))
                .contains(new SpaceCopyEntity(1L, "Orchard", "https://cdn/a.png", T3, false)));
    }

    @Test
    @DisplayName("DELETE marks the space and its memberships deleted and removes their settings")
    void spaceDelete_marksSpaceAndItsMembershipsDeleted_removesSettings() {
        spaceCreator.create(1, T1);
        membershipCreator.create(1, USER_ID, T1);
        membershipCreator.create(1, OTHER_USER_ID, T1);
        membershipCreator.create(2, USER_ID, T1);
        spaceSettingsCreator.create(USER_ID, 1, "NONE");
        spaceSettingsCreator.create(USER_ID, 2, "NONE");

        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T2));

        awaitAsserted(() -> {
            assertThat(spaceCopyEntityRepository.findById(1L))
                    .hasValueSatisfying(space -> assertThat(space.isDeleted()).isTrue());
            assertThat(membershipCopyEntityRepository.findAll())
                    .filteredOn(membership -> membership.id().spaceId() == 1)
                    .containsExactlyInAnyOrder(
                            new MembershipCopyEntity(new MembershipCopyId(1L, USER_ID), T2, true),
                            new MembershipCopyEntity(new MembershipCopyId(1L, OTHER_USER_ID), T2, true));
            assertThat(spaceSettingsEntityRepository.findAllBySpaceId(1)).isEmpty();
        });
        assertThat(membershipCopyEntityRepository.findAllActiveByUserIdJoiningSpace(USER_ID))
                .extracting(membership -> membership.id().spaceId()).containsExactly(2L);
        assertThat(spaceSettingsEntityRepository.findAllBySpaceId(2)).hasSize(1);
    }

    @Test
    @DisplayName("UPDATE older than the DELETE does not restore the space")
    void spaceUpdate_olderThanDelete_isIgnored() {
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "Garden", null));
        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T3));
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T2, "Late", null));

        awaitStable(() -> assertThat(spaceCopyEntityRepository.findById(1L))
                .contains(new SpaceCopyEntity(1L, "Garden", null, T3, true)));
    }

    @Test
    @DisplayName("DELETE of an unknown space stores a deleted row that rejects an older UPDATE")
    void spaceDelete_unknownSpace_storesDeletedRow_rejectingOlderUpdate() {
        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T2));
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "Late", null));

        awaitStable(() -> assertThat(spaceCopyEntityRepository.findById(1L))
                .contains(new SpaceCopyEntity(1L, null, null, T2, true)));
    }
}
