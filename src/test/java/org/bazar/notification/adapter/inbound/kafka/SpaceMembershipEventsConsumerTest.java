package org.bazar.notification.adapter.inbound.kafka;

import org.bazar.notification.KafkaIntegrationTest;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceEvent;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceMembershipEvent;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntity;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyId;
import org.bazar.notification.adapter.outbound.membership.persistence.PendingMembershipEventEntityRepository;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntityRepository;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsId;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.utils.KafkaEventSender;
import org.bazar.notification.utils.MembershipCreator;
import org.bazar.notification.utils.PushJobReader;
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

class SpaceMembershipEventsConsumerTest extends KafkaIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID ADMIN_ID = UUID.fromString("9b2f4c1a-7d3e-4f5a-8b6c-1d2e3f4a5b6c");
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
    private PendingMembershipEventEntityRepository pendingMembershipEventEntityRepository;
    @Autowired
    private SpaceSettingsEntityRepository spaceSettingsEntityRepository;
    @Autowired
    private SpaceCreator spaceCreator;
    @Autowired
    private MembershipCreator membershipCreator;
    @Autowired
    private SpaceSettingsCreator spaceSettingsCreator;
    @Autowired
    private PushJobReader pushJobReader;

    @Test
    @DisplayName("MEMBER_ADDED for a stored space stores an active membership")
    void memberAdded_storedSpace_storesMembership() {
        spaceCreator.create(1, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitAsserted(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T1, false)));
    }

    @Test
    @DisplayName("MEMBER_REMOVED marks the membership deleted and removes only its settings")
    void memberRemoved_marksMembershipDeleted_andRemovesItsSettings() {
        membershipCreator.create(1, USER_ID, T1);
        membershipCreator.create(1, OTHER_USER_ID, T1);
        spaceSettingsCreator.create(USER_ID, 1, "NONE");
        spaceSettingsCreator.create(OTHER_USER_ID, 1, "NONE");

        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));

        awaitAsserted(() -> {
            assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                    .contains(membershipEntity(1, USER_ID, T2, true));
            assertThat(spaceSettingsEntityRepository.findById(new SpaceSettingsId(USER_ID, 1L))).isEmpty();
        });
        assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, OTHER_USER_ID)))
                .hasValueSatisfying(membership -> assertThat(membership.isDeleted()).isFalse());
        assertThat(spaceSettingsEntityRepository.findById(new SpaceSettingsId(OTHER_USER_ID, 1L))).isPresent();
    }

    @Test
    @DisplayName("MEMBER_REMOVED older than the stored membership is ignored")
    void memberRemoved_olderThanStored_isIgnored() {
        membershipCreator.create(1, USER_ID, T2);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T1, ADMIN_ID));

        awaitStable(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T2, false)));
    }

    @Test
    @DisplayName("MEMBER_ADDED older than the removal does not restore the member")
    void memberAdded_olderThanRemoval_isIgnored() {
        spaceCreator.create(1, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitStable(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T2, true)));
        assertThat(pushJobReader.findAll()).extracting(push -> push.body().body())
                .containsExactly("Вас удалили из пространства");
    }

    @Test
    @DisplayName("Member added, removed and added again ends up active")
    void memberAdded_afterRemovedThenAddedAgain_keepsMembership() {
        spaceCreator.create(1, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T3, ADMIN_ID));

        awaitAsserted(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T3, false)));
    }

    @Test
    @DisplayName("MEMBER_ADDED older than the space DELETE is ignored")
    void memberAdded_olderThanSpaceDelete_isIgnored() {
        spaceCreator.create(1, T1);
        membershipCreator.create(1, USER_ID, T1);

        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T3));
        awaitAsserted(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T3, true)));

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T2, ADMIN_ID));

        awaitStable(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T3, true)));
    }

    @Test
    @DisplayName("MEMBER_ADDED for a deleted space is stored but not active")
    void memberAdded_ofDeletedSpace_isStoredButNotActive() {
        kafkaEventSender.send(new SpaceEvent.Updated(1L, T1, "gucci Garden", null));
        kafkaEventSender.send(new SpaceEvent.Deleted(1L, T2));
        awaitAsserted(() -> assertThat(spaceCopyEntityRepository.findById(1L))
                .hasValueSatisfying(space -> assertThat(space.isDeleted()).isTrue()));

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitAsserted(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .isPresent());
        assertThat(membershipCopyEntityRepository.findActiveBySpaceIdAndUserIdJoiningSpace(1, USER_ID)).isEmpty();
        assertThat(pendingMembershipEventEntityRepository.findAll()).isEmpty();
        assertThat(pushJobReader.findAll()).extracting(push -> push.body().body())
                .containsExactly("Вас добавили в пространство");
    }

    @Test
    @DisplayName("Only the newest pending event of a membership is kept")
    void pendingEvents_keepOnlyTheNewestPerMembership() {
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitStable(() -> assertThat(pendingMembershipEventEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .hasValueSatisfying(pending -> assertThat(pending.type()).isEqualTo("REMOVED")));
    }

    @Test
    @DisplayName("MEMBER_ADDED by another user queues a push to the added user")
    void memberAdded_byAnotherUser_queuesPush() {
        spaceCreator.create(1, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, ADMIN_ID));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).containsExactly(new Push(USER_ID,
                new PushBody("Space 1", "Вас добавили в пространство", null, "https://bazar.test/spaces/1",
                        "https://bazar.test/avatars/1.png"))));
    }

    @Test
    @DisplayName("MEMBER_REMOVED by another user queues a push leading to the spaces list")
    void memberRemoved_byAnotherUser_queuesPush() {
        membershipCreator.create(1, USER_ID, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, ADMIN_ID));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).containsExactly(new Push(USER_ID,
                new PushBody("Space 1", "Вас удалили из пространства", null, "https://bazar.test/spaces",
                        "https://bazar.test/avatars/1.png"))));
    }

    @Test
    @DisplayName("User who joins or leaves the space by themselves gets no push")
    void membershipChangedByTheUser_queuesNoPush() {
        spaceCreator.create(1, T1);

        kafkaEventSender.send(new SpaceMembershipEvent.MemberAdded(1L, USER_ID, T1, USER_ID));
        kafkaEventSender.send(new SpaceMembershipEvent.MemberRemoved(1L, USER_ID, T2, USER_ID));

        awaitAsserted(() -> assertThat(membershipCopyEntityRepository.findById(new MembershipCopyId(1L, USER_ID)))
                .contains(membershipEntity(1, USER_ID, T2, true)));
        assertThat(pushJobReader.findAll()).isEmpty();
    }

    private static MembershipCopyEntity membershipEntity(long spaceId, UUID userId, Instant updatedAt,
                                                         boolean deleted) {
        return new MembershipCopyEntity(new MembershipCopyId(spaceId, userId), updatedAt, deleted);
    }
}
