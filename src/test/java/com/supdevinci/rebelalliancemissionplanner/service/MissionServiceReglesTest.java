package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MissionServiceReglesTest {

    private static final int TATOOINE = 1;
    private static final int MILLENNIUM_FALCON = 10;
    private static final int X_WING = 12;
    private static final int INCONNU = 999;

    private MissionService service;

    @BeforeEach
    void setUp() {
        service = new MissionService(
                new MissionRepositoryInMemory(),
                new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(),
                new PersonnageRepositoryInMemory(),
                4);
    }

    // ---------- R1 : tout doit exister dans le catalogue ----------

    @Test
    void r1_planete_inconnue_est_refusee() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Perdue", INCONNU, X_WING, List.of(1)));
    }

    @Test
    void r1_vaisseau_inconnu_est_refuse() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Fantôme", TATOOINE, INCONNU, List.of(1)));
    }

    @Test
    void r1_personnage_inconnu_est_refuse() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Intrus", TATOOINE, MILLENNIUM_FALCON, List.of(14, INCONNU)));
    }

    @Test
    void r1_une_mission_refusee_n_est_pas_enregistree() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Fantôme", TATOOINE, INCONNU, List.of(1)));

        assertTrue(service.listerMissions().isEmpty());
    }

    // ---------- R2 : capacité ----------

    @Test
    void r2_falcon_equipage_de_capacite_plus_un_est_accepte() {
        List<Integer> sept = List.of(13, 14, 25, 31, 1, 9, 18);
        assertDoesNotThrow(() -> service.creerMission("Évasion", TATOOINE, MILLENNIUM_FALCON, sept));
    }

    @Test
    void r2_falcon_equipage_de_capacite_plus_deux_est_refuse() {
        List<Integer> huit = List.of(13, 14, 25, 31, 1, 9, 18, 19);
        assertThrows(EquipageTropNombreuxException.class,
                () -> service.creerMission("Évasion", TATOOINE, MILLENNIUM_FALCON, huit));
    }

    @Test
    void r2_xwing_pilote_seul_est_accepte() {
        assertDoesNotThrow(() -> service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(1)));
    }

    @Test
    void r2_xwing_avec_un_passager_est_refuse() {
        assertThrows(EquipageTropNombreuxException.class,
                () -> service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(1, 9)));
    }

    // ---------- R3 : vaisseau déjà engagé ----------

    @Test
    void r3_deux_missions_sur_le_meme_vaisseau_la_seconde_est_refusee() {
        service.creerMission("Première", TATOOINE, X_WING, List.of(1));

        assertThrows(VaisseauDejaEnMissionException.class,
                () -> service.creerMission("Seconde", TATOOINE, X_WING, List.of(9)));
    }

    // ---------- Tests simples : création et recherche ----------

    @Test
    void une_mission_creee_peut_etre_retrouvee_par_son_id() {
        Mission creee = service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(1));

        Mission trouvee = service.trouverMission(creee.id());

        assertEquals("Reconnaissance", trouvee.nom());
        assertEquals(1, service.listerMissions().size());
    }

    @Test
    void chercher_une_mission_inexistante_leve_une_exception() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.trouverMission(UUID.randomUUID()));
    }

    @Test
    void une_mission_sans_equipage_est_refusee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creerMission("Vide", TATOOINE, X_WING, List.of()));
    }
}