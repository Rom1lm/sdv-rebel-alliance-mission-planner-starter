package com.supdevinci.rebelalliancemissionplanner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RebelAllianceMissionPlannerApplicationTests {

    @Autowired MockMvc mvc;

    @Test
    void contextLoads() {
        // échoue si un bean est mal configuré
    }

    // Le scénario de l'énoncé : catalogue, créer, terminer, réengager le vaisseau
    @Test
    void terminerUneMissionPermetDeReengagerSonVaisseau() throws Exception {
        // Given : le catalogue est consultable et une mission engage le X-wing
        mvc.perform(get("/catalogue/vaisseaux"))
                .andExpect(status().isOk());

        String adresse = mvc.perform(post("/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nom": "Reconnaissance", "planeteId": 3, "vaisseauId": 12, "equipageIds": [1] }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location"); // l'adresse créée

        mvc.perform(get(adresse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vaisseau.nom").value("X-wing"));

        // When : on termine la mission
        mvc.perform(post(adresse + "/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"));

        // Then : le X-wing peut repartir
        mvc.perform(post("/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nom": "Renfort", "planeteId": 4, "vaisseauId": 12, "equipageIds": [9] }
                                """))
                .andExpect(status().isCreated());
    }
}
