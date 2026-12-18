package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MissionControler.class)
public class MissionControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean MissionService service;
    @Test void listerMission() throws Exception {
        UUID id = UUID.randomUUID();
        Mission mission = new Mission(id, "Sauver Leia",
                new Planete(1, "Tatooine"),
                new Vaisseau(1, "Faucon Millenium", 6),
                List.of(new Personnage(1, "Luke Skywalker"), new Personnage(2, "Han Solo")));
        when(service.listerMissions()).thenReturn(List.of(mission));

        mvc.perform(get("/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.missions[0].id").value(id.toString()))
                .andExpect(jsonPath("$.missions[0].nom").value("Sauver Leia"))
                .andExpect(jsonPath("$.missions[0].planete.nom").value("Tatooine"))
                .andExpect(jsonPath("$.missions[0].vaisseau.nom").value("Faucon Millenium"))
                .andExpect(jsonPath("$.missions[0].equipage.length()").value(2))
                .andExpect(jsonPath("$.missions[0].statut").value("EN_COURS"));
    }

}
