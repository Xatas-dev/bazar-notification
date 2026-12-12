package org.bazar.notification.adapter.inbound.rest;

import org.bazar.notification.BaseIntegrationTest;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntity;
import org.bazar.notification.adapter.outbound.push.persistence.PushTargetEntityRepository;
import org.bazar.notification.utils.PushTargetCreator;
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
    void getVapidPublicKey_returnsConfiguredKey() throws Exception {
        mockMvc.perform(asUser(get("/v1/vapid-public-key")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicKey").value(
                        "BEl62iUYgUivxIkv69yViEuiBIa-Ib9-SkvMeAtA3LFgDzkrxZJjSgSnfckjBJuBkr3qBUYIHBQFLXYp5Nksh8U"));
    }

    @Test
    void request_withoutJwt_isUnauthorized() throws Exception {
        mockMvc.perform(get("/v1/vapid-public-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")));
    }

    @Test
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
    void upsertPushTarget_endpointOfAnotherUser_isMovedToCurrentUser() throws Exception {
        pushTargetCreator.create(OTHER_USER_ID, ENDPOINT, Instant.now().minus(1, ChronoUnit.DAYS));

        upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        PushTargetEntity target = single();
        assertThat(target.userId()).isEqualTo(USER_ID);
        assertThat(target.p256dh()).isEqualTo(P256DH);
    }

    @Test
    void upsertPushTarget_rotatedEndpoint_addsSubscriptionAndKeepsOldOne() throws Exception {
        // the old endpoint is removed only when the push service answers 404/410
        pushTargetCreator.create(USER_ID, OTHER_ENDPOINT, Instant.now().minus(1, ChronoUnit.DAYS));

        upsert(USER_ID, request(ENDPOINT, P256DH, AUTH));

        assertThat(pushTargetEntityRepository.findAll())
                .extracting(PushTargetEntity::endpoint)
                .containsExactlyInAnyOrder(OTHER_ENDPOINT, ENDPOINT);
    }

    @Test
    void upsertPushTarget_withoutUserAgent_storesNull() throws Exception {
        mockMvc.perform(asUser(put("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(ENDPOINT, P256DH, AUTH)))
                .andExpect(status().isOk());

        assertThat(single().userAgent()).isNull();
    }

    @Test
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
    void upsertPushTarget_httpEndpoint_isValidationError() throws Exception {
        expectPutValidationError(request("http://push.example.com/x", P256DH, AUTH));
    }

    @Test
    void upsertPushTarget_endpointNotUrl_isValidationError() throws Exception {
        expectPutValidationError(request("https://", P256DH, AUTH));
    }

    @Test
    void upsertPushTarget_tooLongEndpoint_isValidationError() throws Exception {
        expectPutValidationError(request("https://push.example.com/" + "a".repeat(2048), P256DH, AUTH));
    }

    @Test
    void upsertPushTarget_missingFields_isValidationError() throws Exception {
        expectPutValidationError("{\"keys\":{\"p256dh\":\"" + P256DH + "\"}}");
        expectPutValidationError("{\"keys\":{\"p256dh\":\"" + P256DH + "\"},\"endpoint\":\"" + ENDPOINT + "\"}");
        expectPutValidationError("{\"endpoint\":\"" + ENDPOINT + "\"}");
    }

    @Test
    void upsertPushTarget_keyNotBase64Url_isValidationError() throws Exception {
        expectPutValidationError(request(ENDPOINT, "not base64!", AUTH));
    }

    @Test
    void upsertPushTarget_malformedBody_isValidationError() throws Exception {
        expectPutValidationError("{not json");
    }

    @Test
    void deletePushTarget_ownSubscription_removesIt() throws Exception {
        pushTargetCreator.create(USER_ID, ENDPOINT);
        pushTargetCreator.create(USER_ID, OTHER_ENDPOINT);

        deleteTarget(ENDPOINT).andExpect(status().isNoContent());

        assertThat(single().endpoint()).isEqualTo(OTHER_ENDPOINT);
    }

    @Test
    void deletePushTarget_subscriptionOfAnotherUser_keepsIt() throws Exception {
        pushTargetCreator.create(OTHER_USER_ID, ENDPOINT);

        deleteTarget(ENDPOINT).andExpect(status().isNoContent());

        assertThat(pushTargetEntityRepository.count()).isOne();
    }

    @Test
    void deletePushTarget_unknownEndpoint_isNoContent() throws Exception {
        deleteTarget(ENDPOINT).andExpect(status().isNoContent());
    }

    @Test
    void deletePushTarget_missingEndpoint_isValidationError() throws Exception {
        mockMvc.perform(asUser(delete("/v1/push-targets"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void deletePushTarget_withoutJwt_isUnauthorized() throws Exception {
        pushTargetCreator.create(USER_ID, ENDPOINT);

        mockMvc.perform(delete("/v1/push-targets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteRequest(ENDPOINT)))
                .andExpect(status().isUnauthorized());

        assertThat(pushTargetEntityRepository.count()).isOne();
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
        return mockMvc.perform(asUser(delete("/v1/push-targets"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(deleteRequest(endpoint)));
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

    private static String deleteRequest(String endpoint) {
        return "{\"endpoint\":\"%s\"}".formatted(endpoint);
    }
}
