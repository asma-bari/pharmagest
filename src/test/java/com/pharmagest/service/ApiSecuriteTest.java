package com.pharmagest.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecuriteTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sansAuthentification_401() throws Exception {
        mockMvc.perform(get("/api/medicaments")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "PHARMACIEN")
    void pharmacien_peutConsulterLesMedicaments() throws Exception {
        mockMvc.perform(get("/api/medicaments")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "PHARMACIEN")
    void pharmacien_nePeutPasCreerUnMedicament_403() throws Exception {
        mockMvc.perform(post("/api/medicaments").contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_creationInvalide_400() throws Exception {
        mockMvc.perform(post("/api/medicaments").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void alertes_stockFaible_contientLesDonneesDeDemo() throws Exception {
        mockMvc.perform(get("/api/alertes/stock-faible"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].niveau").exists());
    }
}
