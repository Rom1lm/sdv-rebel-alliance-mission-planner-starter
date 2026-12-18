package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

//Test unitaire
class MissionServiceReglesTest {

    private static final int MAX_MISSIONS_EN_COURS = 4;

    private static final int TATOOINE = 1;
    private static final int INCONNU = 999;

    private static final int DEATH_STAR = 9;
    private static final int MILLENNIUM_FALCON = 10;
    private static final int X_WING = 12;
    private static final int REBEL_TRANSPORT = 17;

    private static final int LUKE = 1;
    private static final int LEIA = 5;
    private static final int BIGGS = 9;
    private static final int HAN = 14;
    private static final int WEDGE = 18;

    private MissionService service;

    @BeforeEach
    void preparer() {
        service = new MissionService(
                new MissionRepositoryInMemory(),
                new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(),
                new PersonnageRepositoryInMemory(),
                MAX_MISSIONS_EN_COURS);
    }

    // ---------- Nominal ----------

    @Test
    void creerUneMissionPuisLaRetrouver() {
        // Given
        Mission mission = service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(LUKE));

        // When
        Mission retrouvee = service.trouverMission(mission.id());

        // Then
        assertEquals(mission, retrouvee);
    }

    @Test
    void uneMissionCreeeApparaitDansLaListe() {
        Mission mission = service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(LUKE));

        assertEquals(List.of(mission), service.listerMissions());
    }

    @Test
    void uneMissionInconnueEstIntrouvable() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.trouverMission(UUID.randomUUID()));
    }

    // ---------- R1 : tout doit exister dans le catalogue ----------

    @Test
    void unePlaneteInconnueEstRefusee() {
        var e = assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Perdue", INCONNU, X_WING, List.of(LUKE)));

        assertTrue(e.getMessage().contains("Planète"));
    }

    @Test
    void unVaisseauInconnuEstRefuse() {
        var e = assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Fantôme", TATOOINE, INCONNU, List.of(LUKE)));

        assertTrue(e.getMessage().contains("Vaisseau"));
    }

    @Test
    void unPersonnageInconnuEstRefuse() {
        var e = assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Intrus", TATOOINE, MILLENNIUM_FALCON, List.of(HAN, INCONNU)));

        assertTrue(e.getMessage().contains("Personnage"));
    }

    @Test
    void uneMissionRefuseeNEstPasEnregistree() {
        // Given
        assertThrows(ElementIntrouvableException.class,
                () -> service.creerMission("Fantôme", TATOOINE, INCONNU, List.of(LUKE)));

        // Then
        assertTrue(service.listerMissions().isEmpty());
    }

    // ---------- R2 : 1 pilote + la capacité passagers ----------

    @Test
    void unEquipageDeCapacitePlusUnEstAccepte() {
        Mission mission = service.creerMission("Évasion", TATOOINE, MILLENNIUM_FALCON,
                List.of(13, 14, 25, 31, 1, 9, 18));

        assertEquals(7, mission.personnages().size());
    }

    @Test
    void unEquipageDeCapacitePlusDeuxEstRefuse() {
        var e = assertThrows(EquipageTropNombreuxException.class,
                () -> service.creerMission("Évasion", TATOOINE, MILLENNIUM_FALCON,
                        List.of(13, 14, 25, 31, 1, 9, 18, 19)));

        assertTrue(e.getMessage().contains("8 personnes, maximum 7"));
    }

    @Test
    void unXWingAvecSonPiloteSeulEstAccepte() {
        Mission mission = service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(LUKE));

        assertEquals(1, mission.personnages().size());
    }

    @Test
    void unXWingAvecUnPassagerEstRefuse() {
        assertThrows(EquipageTropNombreuxException.class,
                () -> service.creerMission("Reconnaissance", TATOOINE, X_WING, List.of(LUKE, BIGGS)));
    }

    // ---------- R3 : un vaisseau, une seule mission en cours ----------

    @Test
    void unVaisseauDejaEngageEstRefuse() {
        // Given
        service.creerMission("Première", TATOOINE, X_WING, List.of(LUKE));

        // When
        var e = assertThrows(VaisseauDejaEnMissionException.class,
                () -> service.creerMission("Seconde", TATOOINE, X_WING, List.of(BIGGS)));

        // Then
        assertTrue(e.getMessage().contains("Première"));
    }

    // ---------- R5 : terminer une mission ----------

    @Test
    void terminerUneMissionLibereSonVaisseau() {
        // Given
        Mission premiere = service.creerMission("Première", TATOOINE, X_WING, List.of(LUKE));

        // When
        service.terminerMission(premiere.id());

        // Then
        Mission seconde = service.creerMission("Seconde", TATOOINE, X_WING, List.of(BIGGS));
        assertEquals("X-wing", seconde.vaisseau().nom());
    }

    @Test
    void terminerDeuxFoisEstRefuse() {
        // Given
        Mission mission = service.creerMission("Unique", TATOOINE, X_WING, List.of(LUKE));
        service.terminerMission(mission.id());

        // When / Then
        assertThrows(MissionDejaTermineeException.class, () -> service.terminerMission(mission.id()));
    }

    @Test
    void terminerUneMissionInconnueEstRefuse() {
        assertThrows(ElementIntrouvableException.class,
                () -> service.terminerMission(UUID.randomUUID()));
    }

    // ---------- R6 : missions en cours limitées ----------

    @Test
    void laMissionDeTropEstRefusee() {
        // Given : 4 missions en cours, une par vaisseau
        creerQuatreMissions();

        // When
        var e = assertThrows(TropDeMissionsException.class,
                () -> service.creerMission("Cinq", TATOOINE, X_WING, List.of(WEDGE)));

        // Then : l'appelant connaît la limite
        assertTrue(e.getMessage().contains("4"));
    }

    @Test
    void uneMissionTermineeNeCompteplusDansLaLimite() {
        // Given
        Mission premiere = creerQuatreMissions();

        // When
        service.terminerMission(premiere.id());

        // Then
        Mission cinquieme = service.creerMission("Cinq", TATOOINE, X_WING, List.of(WEDGE));
        assertEquals("Cinq", cinquieme.nom());
    }

    private Mission creerQuatreMissions() {
        Mission premiere = service.creerMission("Une", TATOOINE, X_WING, List.of(LUKE));
        service.creerMission("Deux", TATOOINE, MILLENNIUM_FALCON, List.of(HAN));
        service.creerMission("Trois", TATOOINE, REBEL_TRANSPORT, List.of(LEIA));
        service.creerMission("Quatre", TATOOINE, DEATH_STAR, List.of(BIGGS));
        return premiere;
    }
}
