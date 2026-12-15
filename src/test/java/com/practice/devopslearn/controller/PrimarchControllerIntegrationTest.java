package com.practice.devopslearn.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PrimarchControllerIntegrationTest {

    private static final String BASE_URL = "/api/v1/primarchs";

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    // ---------- GET /api/v1/primarchs ----------

    @Test
    void getAll_returnsAllPrimarchsSortedByName() throws Exception {
        MvcResult result = mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();

        List<String> names = JsonPath.read(result.getResponse().getContentAsString(), "$[*].name");

        assertThat(names)
                .as("Список примархов должен быть непустым и отсортированным по имени")
                .isNotEmpty()
                .isSorted();
    }

    @Test
    void getAll_withUnsupportedMethod_returnsMethodNotAllowed() throws Exception {
        mockMvc.perform(delete(BASE_URL))
                .andExpect(status().isMethodNotAllowed());
    }

    // ---------- GET /api/v1/primarchs/loyalty ----------

    @Test
    void getByLoyalty_returnsOnlyLoyalPrimarchs() throws Exception {
        MvcResult result = mockMvc.perform(get(BASE_URL + "/loyalty").param("isLoyal", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();

        List<Boolean> loyaltyFlags =
                JsonPath.read(result.getResponse().getContentAsString(), "$[*].isLoyal");

        assertThat(loyaltyFlags)
                .as("Все возвращённые примархи должны быть лояльными")
                .isNotEmpty()
                .containsOnly(true);
    }

    @Test
    void getByLoyalty_withoutIsLoyalParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get(BASE_URL + "/loyalty"))
                .andExpect(status().isBadRequest());
    }

    // ---------- GET /api/v1/primarchs/{id} ----------

    @Test
    void getById_existingId_returnsPrimarch() throws Exception {
        String id = createPrimarch("Test Get By Id", true);

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Test Get By Id"))
                .andExpect(jsonPath("$.isLoyal").value(true));
    }

    @Test
    void getById_unknownId_returnsNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/v1/primarchs ----------

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Test Created Primarch", "isLoyal": true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Test Created Primarch"))
                .andExpect(jsonPath("$.isLoyal").value(true));
    }

    @Test
    void create_blankName_returnsBadRequest() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "   ", "isLoyal": true}
                                """))
                .andExpect(status().isBadRequest());
    }

    // ---------- PUT /api/v1/primarchs/{id} ----------

    @Test
    void update_existingId_updatesNameAndLoyalty() throws Exception {
        String id = createPrimarch("Test Before Update", true);

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Test After Update", "isLoyal": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Test After Update"))
                .andExpect(jsonPath("$.isLoyal").value(false));
    }

    @Test
    void update_unknownId_returnsNotFound() throws Exception {
        mockMvc.perform(put(BASE_URL + "/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ghost Primarch", "isLoyal": true}
                                """))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE /api/v1/primarchs/{id} ----------

    @Test
    void delete_existingId_returnsNoContentAndRemovesPrimarch() throws Exception {
        String id = createPrimarch("Test To Delete", true);

        mockMvc.perform(delete(BASE_URL + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_unknownId_returnsNotFound() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    private String createPrimarch(String name, boolean isLoyal) throws Exception {
        MvcResult result = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"isLoyal\":" + isLoyal + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}
