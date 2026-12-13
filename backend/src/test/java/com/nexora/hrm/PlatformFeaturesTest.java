package com.nexora.hrm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Transactions, audit log, paging rules, attachments and password rules. */
@SpringBootTest(properties = {"spring.profiles.active=dev", "app.firebase.credentials=", "app.files.local-dir=target/test-uploads"})
@AutoConfigureMockMvc
class PlatformFeaturesTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    DataStore store;
    final ObjectMapper json = new ObjectMapper();

    // ---- transactions ----

    @Test
    void aFailedTransactionSavesNothing() {
        assertThatThrownBy(() -> store.inTransaction(() -> {
            store.save("txTest", "a", Map.of("v", 1));
            assertThat(store.findById("txTest", "a")).isPresent(); // visible inside the transaction
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(store.findById("txTest", "a")).isEmpty();
    }

    @Test
    void nestedTransactionsCommitTogether() {
        store.inTransaction(() -> {
            store.save("txTest", "outer", Map.of("v", 1));
            store.inTransaction(() -> {
                store.save("txTest", "inner", Map.of("v", 2));
                return null;
            });
            assertThat(store.findAll("txTest").stream().map(d -> d.get("id"))).contains("outer", "inner");
            return null;
        });
        assertThat(store.findById("txTest", "inner")).isPresent();
        assertThat(store.findById("txTest", "outer")).isPresent();
    }

    // ---- paging ----

    @Test
    @WithMockUser(roles = "STAFF")
    void sortingByAnUnknownFieldIsRejected() throws Exception {
        mvc.perform(get("/api/departments").param("sort", "passwordHash")).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void defaultOrderIsNewestFirst() throws Exception {
        JsonNode page = json.readTree(mvc.perform(get("/api/departments").param("size", "100"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode rows = page.get("content");
        for (int i = 1; i < rows.size(); i++) {
            assertThat(rows.get(i - 1).get("createdAt").asText()).isGreaterThanOrEqualTo(rows.get(i).get("createdAt").asText());
        }
    }

    // ---- audit log ----

    @Test
    @WithMockUser(username = "alice", roles = "ADMIN")
    void changesAreWrittenToTheAuditLogWithTheUser() throws Exception {
        String id = firstRecordId();
        String before = mvc.perform(get("/api/departments/" + id)).andReturn().getResponse().getContentAsString();
        Map<?, ?> record = json.readValue(before, Map.class);
        @SuppressWarnings("unchecked") Map<String, Object> body = (Map<String, Object>) record;
        body.put("name", body.get("name") + " (edited)");
        mvc.perform(put("/api/departments/" + id).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isOk());

        JsonNode log = json.readTree(mvc.perform(get("/api/audit-log").param("q", id))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode latest = log.get("content").get(0);
        assertThat(latest.get("user").asText()).isEqualTo("alice");
        assertThat(latest.get("action").asText()).isEqualTo("UPDATE");
        assertThat(latest.get("summary").asText()).contains("name:").contains("(edited)");
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotReadTheAuditLogOrAlerts() throws Exception {
        mvc.perform(get("/api/audit-log")).andExpect(status().isForbidden());
        mvc.perform(get("/api/notifications")).andExpect(status().isForbidden());
    }

    // ---- attachments ----

    @Test
    @WithMockUser(roles = "STAFF")
    void filesCanBeAttachedListedAndDownloaded() throws Exception {
        String id = firstRecordId();
        MockMultipartFile file = new MockMultipartFile("file", "receipt.txt", "text/plain", "hello attachment".getBytes());
        String created = mvc.perform(multipart("/api/attachments").file(file).param("collection", "departments").param("recordId", id))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String attachmentId = json.readTree(created).get("id").asText();

        mvc.perform(get("/api/attachments").param("collection", "departments").param("recordId", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id=='" + attachmentId + "')].fileName").value("receipt.txt"));
        String content = mvc.perform(get("/api/attachments/" + attachmentId + "/download"))
                .andExpect(status().isOk()).andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andReturn().getResponse().getContentAsString();
        assertThat(content).isEqualTo("hello attachment");
        mvc.perform(delete("/api/attachments/" + attachmentId)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void unsafeFileTypesAndUnknownRecordsAreRejected() throws Exception {
        MockMultipartFile exe = new MockMultipartFile("file", "tool.exe", "application/octet-stream", new byte[]{1, 2});
        mvc.perform(multipart("/api/attachments").file(exe).param("collection", "departments").param("recordId", firstRecordId()))
                .andExpect(status().isBadRequest());
        MockMultipartFile txt = new MockMultipartFile("file", "a.txt", "text/plain", "x".getBytes());
        mvc.perform(multipart("/api/attachments").file(txt).param("collection", "departments").param("recordId", "nope"))
                .andExpect(status().isNotFound());
        mvc.perform(multipart("/api/attachments").file(txt).param("collection", "users").param("recordId", "x"))
                .andExpect(status().isBadRequest());
    }

    // ---- passwords ----

    @Test
    void newUsersMustChangeTheirPasswordBeforeUsingTheApp() throws Exception {
        String admin = token("admin", "admin123");
        String username = "u" + System.nanoTime() % 100000;
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("username", username, "fullName", "New Person", "role", "STAFF", "password", "temporary1"))))
                .andExpect(status().isCreated());

        JsonNode login = login(username, "temporary1");
        assertThat(login.at("/user/mustChangePassword").asBoolean()).isTrue();
        String first = login.get("token").asText();
        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + first)).andExpect(status().isForbidden());

        mvc.perform(post("/api/auth/password").header("Authorization", "Bearer " + first).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", "temporary1", "newPassword", "short"))))
                .andExpect(status().isBadRequest());
        String changed = mvc.perform(post("/api/auth/password").header("Authorization", "Bearer " + first).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", "temporary1", "newPassword", "my-own-password"))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String fresh = json.readTree(changed).get("token").asText();
        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + fresh)).andExpect(status().isOk());
    }

    @Test
    void repeatedWrongPasswordsLockTheAccount() throws Exception {
        String admin = token("admin", "admin123");
        String username = "lock" + System.nanoTime() % 100000;
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("username", username, "fullName", "Lock Test", "role", "STAFF", "password", "right-password"))));
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                    .content(json.writeValueAsString(Map.of("username", username, "password", "wrong")))).andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("username", username, "password", "right-password"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Too many")));
    }

    @Test
    void productionRefusesToStartWithoutASigningSecret() {
        assertThatThrownBy(() -> new TokenService("", true, 12)).hasMessageContaining("AUTH_SECRET");
        assertThatThrownBy(() -> new TokenService("too-short", true, 12)).hasMessageContaining("32");
        assertThat(new TokenService("", false, 12).issue(new com.nexora.hrm.security.AuthUser("a", "A", "STAFF", false))).isNotBlank();
    }

    // ---- demo login and dashboard charts ----

    @Test
    void demoLoginSignsInAsAManagerWhenEnabled() throws Exception {
        mvc.perform(get("/api/auth/config")).andExpect(status().isOk()).andExpect(jsonPath("$.demoLogin").value(true));
        JsonNode login = json.readTree(mvc.perform(post("/api/auth/demo")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(login.at("/user/username").asText()).isEqualTo("demo");
        assertThat(login.at("/user/role").asText()).isEqualTo("MANAGER");
        assertThat(login.at("/user/mustChangePassword").asBoolean()).isFalse();
        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + login.get("token").asText())).andExpect(status().isOk());
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + login.get("token").asText())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void dashboardIncludesChartsWithData() throws Exception {
        JsonNode body = json.readTree(mvc.perform(get("/api/dashboard")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(body.get("charts").size()).isGreaterThanOrEqualTo(3);
        for (JsonNode chart : body.get("charts")) {
            assertThat(chart.get("title").asText()).isNotBlank();
            assertThat(chart.get("type").asText()).isIn("bars", "columns", "donut");
            assertThat(chart.get("data").isArray()).isTrue();
            chart.get("data").forEach(d -> assertThat(d.get("value").asDouble()).isGreaterThanOrEqualTo(0));
        }
    }

    /** Read straight from the store: a token request here would replace the test's mock user. */
    private String firstRecordId() {
        return (String) store.query("departments", "createdAt", true, 0, 1).rows().get(0).get("id");
    }

    private JsonNode login(String username, String password) throws Exception {
        return json.readTree(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private String token(String username, String password) throws Exception {
        return login(username, password).get("token").asText();
    }
}
