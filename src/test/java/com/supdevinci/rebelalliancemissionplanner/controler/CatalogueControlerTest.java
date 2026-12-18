package com.supdevinci.rebelalliancemissionplanner.controler;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.controller.CatalogueControler;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CatalogueControler.class)
class CatalogueControlerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean CatalogueService service;

    @Test
    void listerLesVaisseaux() throws Exception {
        when(service.listerVaisseaux()).thenReturn(List.of(new Vaisseau(10, "Millennium Falcon", 6)));

        mockMvc.perform(get("/catalogue/vaisseaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.vaisseaux[0].nom").value("Millennium Falcon"))
                .andExpect(jsonPath("$.vaisseaux[0].capacitePassagers").value(6));
    }

    @Test
    void listerLesPlanetes() throws Exception {
        when(service.listerPlanetes()).thenReturn(List.of(new Planete(1, "Tatooine"), new Planete(4, "Hoth")));

        mockMvc.perform(get("/catalogue/planetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.planetes[1].nom").value("Hoth"));
    }

    @Test
    void listerLesPersonnages() throws Exception {
        when(service.listerPersonnages()).thenReturn(List.of(new Personnage(1, "Luke Skywalker")));

        mockMvc.perform(get("/catalogue/personnages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personnages[0].nom").value("Luke Skywalker"));
    }
}
