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

