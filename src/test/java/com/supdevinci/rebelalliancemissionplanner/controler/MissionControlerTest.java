package com.supdevinci.rebelalliancemissionplanner.controler;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.controller.MissionControler;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(MissionControler.class)
class MissionControlerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean MissionService service;

    private static final UUID ID = UUID.randomUUID();
    private static final Mission RECONNAISSANCE = new Mission(ID, "Reconnaissance",
            new Planete(3, "Yavin IV"), new Vaisseau(12, "X-wing", 0),
            List.of(new Personnage(1, "Luke Skywalker")));
    private static final String CORPS_VALIDE = """
            { "nom": "Reconnaissance", "planeteId": 3, "vaisseauId": 12, "equipageIds": [1] }
            """;

    @Test
    void listerRenvoieLesMissionsEtLeTotal() throws Exception {
        when(service.listerMissions()).thenReturn(List.of(RECONNAISSANCE));

        mockMvc.perform(get("/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.missions[0].nom").value("Reconnaissance"));
    }

    @Test
    void consulterRenvoieLesNoms() throws Exception {
        when(service.trouverMission(ID)).thenReturn(RECONNAISSANCE);

        mockMvc.perform(get("/missions/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planete.nom").value("Yavin IV"))
                .andExpect(jsonPath("$.vaisseau.nom").value("X-wing"))
                .andExpect(jsonPath("$.equipage[0].nom").value("Luke Skywalker"))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
    }

    @Test
    void consulterUneMissionInconnueRenvoie404() throws Exception {
        when(service.trouverMission(ID)).thenThrow(new ElementIntrouvableException("Mission", ID));

        mockMvc.perform(get("/missions/" + ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Mission introuvable dans le catalogue : id " + ID));
    }

    @Test
    void consulterAvecUnIdentifiantMalFormeRenvoie400() throws Exception {
        mockMvc.perform(get("/missions/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void creerRenvoie201EtLAdresse() throws Exception {
        when(service.creerMission("Reconnaissance", 3, 12, List.of(1))).thenReturn(RECONNAISSANCE);

        creer(CORPS_VALIDE)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/missions/" + ID)))
                .andExpect(jsonPath("$.nom").value("Reconnaissance"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{ \"nom\": \"\", \"planeteId\": 3, \"vaisseauId\": 12, \"equipageIds\": [1] }",
            "{ \"nom\": \"Vide\", \"planeteId\": 3, \"vaisseauId\": 12, \"equipageIds\": [] }",
            "{ \"nom\": \"Zéro\", \"planeteId\": 0, \"vaisseauId\": 12, \"equipageIds\": [1] }",
            "{ \"nom\": \"Trou\", \"planeteId\": 3, \"vaisseauId\": 12, \"equipageIds\": [null] }",
            "{ \"nom\": "
    })
    void creerAvecUnCorpsInvalideRenvoie400SansAppelerLeService(String corps) throws Exception {
        creer(corps).andExpect(status().isBadRequest());

        verify(service, never()).creerMission(any(), anyInt(), anyInt(), any());
    }

    @Test
    void creerVersUnePlaneteInconnueRenvoie404() throws Exception {
        when(service.creerMission(any(), anyInt(), anyInt(), any()))
                .thenThrow(new ElementIntrouvableException("Planète", 999));

        creer(CORPS_VALIDE).andExpect(status().isNotFound());
    }

    @Test
    void creerAvecUnEquipageTropNombreuxRenvoie422() throws Exception {
        when(service.creerMission(any(), anyInt(), anyInt(), any()))
                .thenThrow(new EquipageTropNombreuxException("X-wing", 2, 1));

        creer(CORPS_VALIDE)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void creerAvecUnVaisseauDejaEngageRenvoie409() throws Exception {
        when(service.creerMission(any(), anyInt(), anyInt(), any()))
                .thenThrow(new VaisseauDejaEnMissionException("X-wing", "Première"));

        creer(CORPS_VALIDE).andExpect(status().isConflict());
    }

    @Test
    void creerAuDelaDeLaLimiteRenvoie409() throws Exception {
        when(service.creerMission(any(), anyInt(), anyInt(), any()))
                .thenThrow(new TropDeMissionsException(4));

        creer(CORPS_VALIDE).andExpect(status().isConflict());
    }

    @Test
    void uneErreurInattendueRenvoie500SansDetailInterne() throws Exception {
        when(service.creerMission(any(), anyInt(), anyInt(), any()))
                .thenThrow(new IllegalStateException("détail interne"));

        creer(CORPS_VALIDE)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Une erreur interne est survenue"));
    }

    @Test
    void terminerRenvoieLaMissionTerminee() throws Exception {
        when(service.terminerMission(ID)).thenReturn(RECONNAISSANCE.terminer());

        mockMvc.perform(post("/missions/" + ID + "/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"));
    }

    @Test
    void terminerUneMissionDejaTermineeRenvoie409() throws Exception {
        when(service.terminerMission(ID)).thenThrow(new MissionDejaTermineeException("Reconnaissance"));

        mockMvc.perform(post("/missions/" + ID + "/terminer"))
                .andExpect(status().isConflict());
    }

    private ResultActions creer(String corps) throws Exception {
        return mockMvc.perform(post("/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corps));
    }
}
