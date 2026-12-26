package org.bazar.notification.adapter.inbound.kafka;

import org.bazar.notification.KafkaIntegrationTest;
import org.bazar.notification.adapter.outbound.membership.persistence.MembershipCopyEntityRepository;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.bazar.notification.adapter.outbound.user.persistence.UserCopyEntityRepository;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.utils.KafkaEventSender;
import org.bazar.notification.utils.MembershipCreator;
import org.bazar.notification.utils.PushJobReader;
import org.bazar.notification.utils.SpaceSettingsCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.test.utils.ContainerTestUtils;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.bazar.notification.utils.AwaitUtils.awaitAsserted;

class ChatMessageEventsConsumerTest extends KafkaIntegrationTest {

    private static final UUID AUTHOR_ID = UUID.fromString("6efa19e2-4d16-4851-8da0-4dd356e2c675");
    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID OTHER_USER_ID = UUID.fromString("6f1c2d3e-4b5a-4c7d-8e9f-0a1b2c3d4e5f");
    private static final Instant T1 = Instant.parse("2026-12-14T10:00:00.000001Z");
    private static final Instant T2 = Instant.parse("2026-12-14T11:00:00.000002Z");

    @Autowired
    private KafkaEventSender kafkaEventSender;
    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;
    @Autowired
    private MembershipCreator membershipCreator;
    @Autowired
    private MembershipCopyEntityRepository membershipCopyEntityRepository;
    @Autowired
    private SpaceCopyEntityRepository spaceCopyEntityRepository;
    @Autowired
    private SpaceSettingsCreator spaceSettingsCreator;
    @Autowired
    private UserCopyEntityRepository userCopyEntityRepository;
    @Autowired
    private PushJobReader pushJobReader;

    /** The consumer starts from the latest offset, so an event sent before the assignment would be lost. */
    @BeforeEach
    void waitForAssignment() {
        kafkaListenerEndpointRegistry.getListenerContainers()
                .forEach(container -> ContainerTestUtils.waitForAssignment(container, 1));
    }

    @Test
    @DisplayName("CREATED queues a push to every member except the author")
    void created_queuesPushToEveryoneButAuthor() {
        membershipCreator.create(6, AUTHOR_ID, T1);
        membershipCreator.create(6, USER_ID, T1);
        membershipCreator.create(6, OTHER_USER_ID, T1);
        membershipCreator.create(7, UUID.randomUUID(), T1);

        kafkaEventSender.sendRawChatMessageEvent("""
                {
                    "type": "CREATED",
                    "spaceId": 6,
                    "chatId": 4,
                    "messageId": 277,
                    "author": {
                        "id": "6efa19e2-4d16-4851-8da0-4dd356e2c675",
                        "displayName": "MY boy",
                        "avatarUrl": "https://bazar.test/users/my-boy.png"
                    },
                    "content": "Хай",
                    "createdAt": "2026-12-26T12:34:59.491072Z"
                }
                """);

        PushBody body = new PushBody("Space 6", "MY boy\nХай", "space-6-chat", "https://bazar.test/spaces/6/chat",
                "https://bazar.test/users/my-boy.png");
        awaitAsserted(() -> assertThat(pushJobReader.findAll()).containsExactlyInAnyOrder(
                new Push(USER_ID, body), new Push(OTHER_USER_ID, body)));
    }

    @Test
    @DisplayName("Members with level NONE and removed members get no push, level ALL does")
    void created_skipsMutedAndRemovedMembers() {
        UUID removedUserId = UUID.randomUUID();
        membershipCreator.create(6, USER_ID, T1);
        membershipCreator.create(6, OTHER_USER_ID, T1);
        membershipCreator.create(6, removedUserId, T1);
        spaceSettingsCreator.create(USER_ID, 6, "NONE");
        spaceSettingsCreator.create(OTHER_USER_ID, 6, "ALL");
        membershipCopyEntityRepository.upsertIfNewer(6, removedUserId, T2, true);

        kafkaEventSender.sendRawChatMessageEvent(created(6, "\"MY boy\"", "\"Хай\""));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).extracting(Push::recipientId)
                .containsExactly(OTHER_USER_ID));
    }

    @Test
    @DisplayName("Author name missing in the event is taken from the stored user")
    void created_withoutAuthorName_usesStoredUser() {
        membershipCreator.create(6, USER_ID, T1);
        userCopyEntityRepository.upsert(AUTHOR_ID, "Pens", null, T1);

        kafkaEventSender.sendRawChatMessageEvent(created(6, "null", "\"Хай\""));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).extracting(push -> push.body().body())
                .containsExactly("Pens\nХай"));
    }

    @Test
    @DisplayName("Unknown author and empty text give generic ones, no avatar gives no icon")
    void created_unknownAuthorAndNoText_usesFallbacks() {
        membershipCreator.create(6, USER_ID, T1);

        kafkaEventSender.sendRawChatMessageEvent(created(6, "null", "null"));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).extracting(Push::body)
                .containsExactly(new PushBody("Space 6", "Неизвестный пользователь\nНовое сообщение", "space-6-chat",
                        "https://bazar.test/spaces/6/chat", null)));
    }

    @Test
    @DisplayName("Unknown types and messages of unknown or deleted spaces are skipped, the next event is handled")
    void skippedEvents_doNotBlockTheNextOne() {
        membershipCreator.create(6, USER_ID, T1);
        membershipCreator.create(7, USER_ID, T1);
        spaceCopyEntityRepository.markDeletedIfNewer(7, T2);

        kafkaEventSender.sendRawChatMessageEvent("{\"type\": \"EDITED\", \"spaceId\": 6, \"messageId\": 277}");
        kafkaEventSender.sendRawChatMessageEvent(created(404, "\"MY boy\"", "\"Хай\""));
        kafkaEventSender.sendRawChatMessageEvent(created(7, "\"MY boy\"", "\"Хай\""));
        kafkaEventSender.sendRawChatMessageEvent(created(6, "\"MY boy\"", "\"Хай\""));

        awaitAsserted(() -> assertThat(pushJobReader.findAll()).extracting(push -> push.body().tag())
                .containsExactly("space-6-chat"));
    }

    private static String created(long spaceId, String authorNameJson, String contentJson) {
        return """
                {"type": "CREATED", "spaceId": %d, "chatId": 4, "messageId": 277,
                 "author": {"id": "%s", "displayName": %s}, "content": %s,
                 "createdAt": "2026-12-26T12:34:59.491072Z"}
                """.formatted(spaceId, AUTHOR_ID, authorNameJson, contentJson);
    }
}
