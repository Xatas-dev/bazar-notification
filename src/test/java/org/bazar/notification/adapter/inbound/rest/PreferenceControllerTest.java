package org.bazar.notification.adapter.inbound.rest;

import org.bazar.notification.BaseIntegrationTest;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntity;
import org.bazar.notification.adapter.outbound.settings.persistence.SpaceSettingsEntityRepository;
import org.bazar.notification.utils.MembershipCreator;
import org.bazar.notification.utils.SpaceSettingsCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PreferenceControllerTest extends BaseIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID OTHER_USER_ID = UUID.fromString("6f1c2d3e-4b5a-4c7d-8e9f-0a1b2c3d4e5f");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MembershipCreator membershipCreator;
    @Autowired
    private SpaceSettingsCreator spaceSettingsCreator;
    @Autowired
    private SpaceSettingsEntityRepository spaceSettingsEntityRepository;
    @Autowired
    private JdbcClient jdbcClient;

    @Test
    @DisplayName("GET preferences returns the level of every space the user is a member of")
    void getPreferences_returnsLevelsOfMemberSpaces() throws Exception {
        membershipCreator.create(12, USER_ID);
        membershipCreator.create(7, USER_ID);
        membershipCreator.create(30, OTHER_USER_ID);
        membershipCreator.create(7, OTHER_USER_ID);
        spaceSettingsCreator.create(USER_ID, 12, "NONE");
        spaceSettingsCreator.create(OTHER_USER_ID, 7, "NONE");

        mockMvc.perform(asUser(get("/v1/preferences")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"spaces":[{"spaceId":7,"level":"all"},{"spaceId":12,"level":"none"}]}
                        """, org.springframework.test.json.JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("GET preferences returns an empty list when the user has no spaces")
    void getPreferences_noSpaces_returnsEmptyList() throws Exception {
        mockMvc.perform(asUser(get("/v1/preferences")))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"spaces\":[]}", org.springframework.test.json.JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("GET preferences without a JWT is 401")
    void getPreferences_withoutJwt_isUnauthorized() throws Exception {
        mockMvc.perform(get("/v1/preferences"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists(HttpHeaders.WWW_AUTHENTICATE));
    }

    @Test
    @DisplayName("PUT space preference stores the level for a space the user is a member of")
    void putSpacePreference_memberSpace_storesLevel() throws Exception {
        membershipCreator.create(7, USER_ID);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"none\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"spaceId\":7,\"level\":\"none\"}",
                        org.springframework.test.json.JsonCompareMode.STRICT));

        List<SpaceSettingsEntity> settings = spaceSettingsEntityRepository.findAllByUserId(USER_ID);
        assertThat(settings).hasSize(1);
        assertThat(settings.getFirst().id().spaceId()).isEqualTo(7L);
        assertThat(settings.getFirst().level()).isEqualTo("NONE");
    }

    @Test
    @DisplayName("PUT space preference overwrites the level and updatedAt of stored settings")
    void putSpacePreference_existingSettings_updatesLevelAndUpdatedAt() throws Exception {
        Instant before = Instant.now().minus(1, ChronoUnit.DAYS);
        membershipCreator.create(7, USER_ID);
        spaceSettingsCreator.create(USER_ID, 7, "NONE", before);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"all\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("all"));

        SpaceSettingsEntity settings = spaceSettingsEntityRepository.findAllByUserId(USER_ID).getFirst();
        assertThat(settings.level()).isEqualTo("ALL");
        assertThat(settings.updatedAt()).isAfter(before);
        mockMvc.perform(asUser(get("/v1/preferences")))
                .andExpect(jsonPath("$.spaces[0].level").value("all"));
    }

    @Test
    @DisplayName("PUT space preference for a space the user is not a member of is 404")
    void putSpacePreference_notMember_isNotFound() throws Exception {
        membershipCreator.create(7, OTHER_USER_ID);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"none\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("""
                        {"code":"USER_NOT_MEMBER","message":"Пользователь не является участником спейса"}
                        """, org.springframework.test.json.JsonCompareMode.STRICT));

        assertThat(spaceSettingsEntityRepository.count()).isZero();
    }

    @Test
    @DisplayName("GET preferences skips removed memberships and deleted spaces")
    void getPreferences_skipsRemovedMembershipsAndDeletedSpaces() throws Exception {
        membershipCreator.create(7, USER_ID);
        membershipCreator.create(12, USER_ID);
        membershipCreator.create(30, USER_ID);
        jdbcClient.sql("update membership_copy set is_deleted = true where space_id = 12").update();
        jdbcClient.sql("update space_copy set is_deleted = true where space_id = 30").update();

        mockMvc.perform(asUser(get("/v1/preferences")))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"spaces\":[{\"spaceId\":7,\"level\":\"all\"}]}",
                        org.springframework.test.json.JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("PUT space preference for a removed membership or a deleted space is 404")
    void putSpacePreference_removedMembershipOrDeletedSpace_isNotFound() throws Exception {
        membershipCreator.create(12, USER_ID);
        membershipCreator.create(30, USER_ID);
        jdbcClient.sql("update membership_copy set is_deleted = true where space_id = 12").update();
        jdbcClient.sql("update space_copy set is_deleted = true where space_id = 30").update();

        for (long spaceId : new long[]{12, 30}) {
            mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", spaceId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"level\":\"none\"}"))
                    .andExpect(status().isNotFound());
        }
        assertThat(spaceSettingsEntityRepository.count()).isZero();
    }

    @Test
    @DisplayName("PUT space preference with an unknown level is a validation error")
    void putSpacePreference_unknownLevel_isValidationError() throws Exception {
        membershipCreator.create(7, USER_ID);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"mentions\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }

    @Test
    @DisplayName("PUT space preference with a level in another case is a validation error")
    void putSpacePreference_upperCaseLevel_isValidationError() throws Exception {
        membershipCreator.create(7, USER_ID);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"ALL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("PUT space preference without a level is a validation error")
    void putSpacePreference_missingLevel_isValidationError() throws Exception {
        membershipCreator.create(7, USER_ID);

        mockMvc.perform(asUser(put("/v1/preferences/spaces/{spaceId}", 7))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("PUT space preference with a non-numeric space id is a validation error")
    void putSpacePreference_invalidSpaceId_isValidationError() throws Exception {
        mockMvc.perform(asUser(put("/v1/preferences/spaces/abc"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"none\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("Unknown path is a 404 error")
    void unknownPath_isNotFoundError() throws Exception {
        mockMvc.perform(asUser(get("/v1/unknown")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    private static MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder request) {
        return request.with(jwt().jwt(jwt -> jwt.subject(USER_ID.toString())));
    }
}
