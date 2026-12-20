package org.bazar.notification.adapter.inbound.rest;

import org.bazar.notification.BaseIntegrationTest;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntity;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntityRepository;
import org.bazar.notification.utils.PushTargetCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PushTargetControllerTest extends BaseIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID OTHER_USER_ID = UUID.fromString("6f1c2d3e-4b5a-4c7d-8e9f-0a1b2c3d4e5f");
    private static final String ENDPOINT = "https://fcm.googleapis.com/fcm/send/dXJ0";
    private static final String OTHER_ENDPOINT = "https://web.push.apple.com/QGuQyavXutnMH";
    private static final String P256DH =
            "BNcRdreALRFXTkOOUHK1EtK2wtaz5Ry4YfYCA_0QTpQtUbVlUls0VJXg7A8u-Ts1XbjhazAkj7I99e8QcYP7DkM";
    private static final String AUTH = "tBHItJI5svbpez7KI4CCXg";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PushTargetCreator pushTargetCreator;
    @Autowired
    private PushTargetEntityRepository pushTargetEntityRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET VAPID public key returns the configured key")
    void getVapidPublicKey_returnsConfiguredKey() throws Exception {
        mockMvc.perform(asUser(get("/v1/vapid-public-key")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicKey").value(
                        "BP2cYuGuKko8K3v4xbRK62GuH57_3daVqV7w2kxFZl78CSUDgmCrUZY0XxfoV8XbO9C8DszCwFyGGnCfiljj25U"));
    }

    @Test
    @DisplayName("Request without a JWT is 401")
    void request_withoutJwt_isUnauthorized() throws Exception {
        mockMvc.perform(get("/v1/vapid-public-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")));
    }

    @Test
    @DisplayName("Request with a JWT subject that is not a user id is 401")
    void request_withSubjectNotUserId_isUnauthorized() throws Exception {
        mockMvc.perform(put("/v1/push-targets")
                        .with(jwt().jwt(jwt -> jwt.subject("service-account")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(ENDPOINT, P256DH, AUTH)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NOT_AUTHENTICATED"));

        assertThat(pushTargetEntityRepository.count()).isZero();
    }

    @Test
    @DisplayName("PUT push target with a new endpoint stores the subscription")
    void upsertPushTarget_newEndpoint_storesSubscription() throws Exception {
        JsonNode response = upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        assertThat(response.get("endpoint").asString()).isEqualTo(ENDPOINT);
        Instant createdAt = Instant.parse(response.get("createdAt").asString());
        assertThat(Instant.parse(response.get("updatedAt").asString())).isEqualTo(createdAt);
        PushTargetEntity target = single();
        assertThat(target.userId()).isEqualTo(USER_ID);
        assertThat(target.endpoint()).isEqualTo(ENDPOINT);
        assertThat(target.p256dh()).isEqualTo(P256DH);
        assertThat(target.auth()).isEqualTo(AUTH);
        assertThat(target.userAgent()).isEqualTo("Mozilla/5.0 Test");
        assertThat(target.createdAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("PUT push target with a stored endpoint updates its keys and keeps createdAt")
    void upsertPushTarget_sameEndpoint_updatesKeysAndKeepsCreatedAt() throws Exception {
        Instant createdAt = Instant.now().minus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MICROS);
        pushTargetCreator.create(USER_ID, ENDPOINT, createdAt);

        JsonNode response = upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        assertThat(Instant.parse(response.get("createdAt").asString())).isEqualTo(createdAt);
        assertThat(Instant.parse(response.get("updatedAt").asString())).isAfter(createdAt);
        PushTargetEntity target = single();
        assertThat(target.p256dh()).isEqualTo(P256DH);
        assertThat(target.auth()).isEqualTo(AUTH);
        assertThat(target.userAgent()).isEqualTo("Mozilla/5.0 Test");
    }

    @Test
    @DisplayName("PUT push target with an endpoint of another user moves it to the current user")
    void upsertPushTarget_endpointOfAnotherUser_isMovedToCurrentUser() throws Exception {
        pushTargetCreator.create(OTHER_USER_ID, ENDPOINT, Instant.now().minus(1, ChronoUnit.DAYS));

        upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        PushTargetEntity target = single();
        assertThat(target.userId()).isEqualTo(USER_ID);
        assertThat(target.p256dh()).isEqualTo(P256DH);
    }

    @Test
    @DisplayName("PUT push target with a rotated endpoint adds a subscription and keeps the old one")
    void upsertPushTarget_rotatedEndpoint_addsSubscriptionAndKeepsOldOne() throws Exception {
        // the old endpoint is removed only when the push service answers 404/410
        pushTargetCreator.create(USER_ID, OTHER_ENDPOINT, Instant.now().minus(1, ChronoUnit.DAYS));

        upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        assertThat(pushTargetEntityRepository.findAll())
                .extracting(PushTargetEntity::endpoint)
                .containsExactlyInAnyOrder(OTHER_ENDPOINT, ENDPOINT);
    }

    @Test
    @DisplayName("PUT push target without User-Agent stores null")
    void upsertPushTarget_withoutUserAgent_storesNull() throws Exception {
        mockMvc.perform(asUser(put("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(ENDPOINT, P256DH, AUTH)))
                .andExpect(status().isOk());

        assertThat(single().userAgent()).isNull();
    }

    @Test
    @DisplayName("PUT push target without User-Agent keeps the stored one")
    void upsertPushTarget_withoutUserAgent_keepsStoredOne() throws Exception {
        pushTargetCreator.create(USER_ID, ENDPOINT, Instant.now().minus(1, ChronoUnit.DAYS));

        mockMvc.perform(asUser(put("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(ENDPOINT, P256DH, AUTH)))
                .andExpect(status().isOk());

        PushTargetEntity target = single();
        assertThat(target.userAgent()).isEqualTo("old-agent");
        assertThat(target.p256dh()).isEqualTo(P256DH);
    }

    @Test
    @DisplayName("PUT push target with an endpoint outside the allowed push services is rejected")
    void upsertPushTarget_endpointNotOnPushService_isPushServiceNotAllowed() throws Exception {
        mockMvc.perform(asUser(put("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("https://internal-service.local/admin", P256DH, AUTH)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PUSH_SERVICE_NOT_ALLOWED"))
                .andExpect(jsonPath("$.message").value("Неподдерживаемый push-сервис"));

        assertThat(pushTargetEntityRepository.count()).isZero();
    }

    @Test
    @DisplayName("PUT push target with an http endpoint is a validation error")
    void upsertPushTarget_httpEndpoint_isValidationError() throws Exception {
        expectPutValidationError(request("http://push.example.com/x", P256DH, AUTH));
    }

    @Test
    @DisplayName("PUT push target with an endpoint that is not a URL is a validation error")
    void upsertPushTarget_endpointNotUrl_isValidationError() throws Exception {
        expectPutValidationError(request("https://", P256DH, AUTH));
    }

    @Test
    @DisplayName("PUT push target with a too long endpoint is a validation error")
    void upsertPushTarget_tooLongEndpoint_isValidationError() throws Exception {
        expectPutValidationError(request("https://push.example.com/" + "a".repeat(2048), P256DH, AUTH));
    }

    @Test
    @DisplayName("PUT push target with missing fields is a validation error")
    void upsertPushTarget_missingFields_isValidationError() throws Exception {
        expectPutValidationError("{\"keys\":{\"p256dh\":\"" + P256DH + "\"}}");
        expectPutValidationError("{\"keys\":{\"p256dh\":\"" + P256DH + "\"},\"endpoint\":\"" + ENDPOINT + "\"}");
        expectPutValidationError("{\"endpoint\":\"" + ENDPOINT + "\"}");
    }

    @Test
    @DisplayName("PUT push target with a key that is not base64url is a validation error")
    void upsertPushTarget_keyNotBase64Url_isValidationError() throws Exception {
        expectPutValidationError(request(ENDPOINT, "not base64!", AUTH));
    }

    @Test
    @DisplayName("PUT push target with a malformed body is a validation error")
    void upsertPushTarget_malformedBody_isValidationError() throws Exception {
        expectPutValidationError("{not json");
    }

    @Test
    @DisplayName("DELETE push target removes the own subscription")
    void deletePushTarget_ownSubscription_removesIt() throws Exception {
        pushTargetCreator.create(USER_ID, ENDPOINT);
        pushTargetCreator.create(USER_ID, OTHER_ENDPOINT);

        deleteTarget(ENDPOINT).andExpect(status().isNoContent());

        assertThat(single().endpoint()).isEqualTo(OTHER_ENDPOINT);
    }

    @Test
    @DisplayName("DELETE push target keeps a subscription of another user")
    void deletePushTarget_subscriptionOfAnotherUser_keepsIt() throws Exception {
        pushTargetCreator.create(OTHER_USER_ID, ENDPOINT);

        deleteTarget(ENDPOINT).andExpect(status().isNoContent());

        assertThat(pushTargetEntityRepository.count()).isOne();
    }

    @Test
    @DisplayName("DELETE push target with an unknown endpoint is 204")
    void deletePushTarget_unknownEndpoint_isNoContent() throws Exception {
        deleteTarget(ENDPOINT).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE push target without an endpoint is a validation error")
    void deletePushTarget_missingEndpoint_isValidationError() throws Exception {
        expectDeleteValidationError(asUser(delete("/v1/push-targets")));
    }

    @Test
    @DisplayName("DELETE push target with a blank endpoint is a validation error")
    void deletePushTarget_blankEndpoint_isValidationError() throws Exception {
        expectDeleteValidationError(asUser(delete("/v1/push-targets").queryParam("endpoint", "")));
    }

    @Test
    @DisplayName("DELETE push target with an endpoint longer than 2048 is a validation error")
    void deletePushTarget_tooLongEndpoint_isValidationError() throws Exception {
        String endpoint = "https://fcm.googleapis.com/" + "a".repeat(2048);

        expectDeleteValidationError(asUser(delete("/v1/push-targets").queryParam("endpoint", endpoint)));
    }


    private JsonNode upsert(UUID userId, String body) throws Exception {
        String response = mockMvc.perform(put("/v1/push-targets")
                        .with(jwt().jwt(jwt -> jwt.subject(userId.toString())))
                        .header(HttpHeaders.USER_AGENT, "Mozilla/5.0 Test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response);
    }

    private ResultActions deleteTarget(String endpoint) throws Exception {
        return mockMvc.perform(asUser(delete("/v1/push-targets").queryParam("endpoint", endpoint)));
    }

    private void expectDeleteValidationError(MockHttpServletRequestBuilder request) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }

    private void expectPutValidationError(String body) throws Exception {
        mockMvc.perform(asUser(put("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }

    private PushTargetEntity single() {
        List<PushTargetEntity> targets = pushTargetEntityRepository.findAll();
        assertThat(targets).hasSize(1);
        return targets.getFirst();
    }

    private static MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder request) {
        return request.with(jwt().jwt(jwt -> jwt.subject(USER_ID.toString())));
    }

    private static String request(String endpoint, String p256dh, String auth) {
        return """
                {"endpoint":"%s","keys":{"p256dh":"%s","auth":"%s"}}
                """.formatted(endpoint, p256dh, auth);
    }
}
