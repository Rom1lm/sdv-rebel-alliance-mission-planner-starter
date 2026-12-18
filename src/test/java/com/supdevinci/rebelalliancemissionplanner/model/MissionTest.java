package com.supdevinci.rebelalliancemissionplanner.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

// Test unitaire : une mission invalide ne peut pas être construite.
class MissionTest {

    private static final UUID ID = UUID.randomUUID();
    private static final Planete HOTH = new Planete(4, "Hoth");
    private static final Vaisseau FALCON = new Vaisseau(10, "Millennium Falcon", 6);
    private static final Personnage HAN = new Personnage(14, "Han Solo");
    private static final Personnage CHEWBACCA = new Personnage(13, "Chewbacca");

    @Test
    void creerUneMissionValide() {
        // When
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN, CHEWBACCA));

        // Then
        assertEquals("Évacuation", mission.nom());
        assertEquals(List.of(HAN, CHEWBACCA), mission.personnages());
    }

    @Test
    void uneNouvelleMissionEstEnCours() {
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN));

        assertEquals(StatutMission.EN_COURS, mission.statut());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void unNomBlancEstRefuse(String nom) {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission(ID, nom, HOTH, FALCON, List.of(HAN)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void unEquipageVideEstRefuse(List<Personnage> equipage) {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Mission(ID, "Évacuation", HOTH, FALCON, equipage));

        assertTrue(e.getMessage().contains("au moins un membre d'équipage"));
    }

    @Test
    void unMembreDEquipageNullEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission(ID, "Évacuation", HOTH, FALCON, Arrays.asList(HAN, null)));
    }

    @Test
    void unIdentifiantAbsentEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission(null, "Évacuation", HOTH, FALCON, List.of(HAN)));
    }

    @Test
    void unePlaneteAbsenteEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission(ID, "Évacuation", null, FALCON, List.of(HAN)));
    }

    @Test
    void unVaisseauAbsentEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission(ID, "Évacuation", HOTH, null, List.of(HAN)));
    }

    @Test
    void viderLaListeDOrigineNeModifiePasLEquipage() {
        // Given
        List<Personnage> equipage = new ArrayList<>(List.of(HAN, CHEWBACCA));
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, equipage);

        // When
        equipage.clear();

        // Then
        assertEquals(2, mission.personnages().size());
    }

    // ---------- R5 : terminer ----------

    @Test
    void terminerRenvoieUneMissionTerminee() {
        // Given
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN));

        // When
        Mission terminee = mission.terminer();

        // Then
        assertEquals(StatutMission.TERMINEE, terminee.statut());
        assertEquals(ID, terminee.id());
    }

    @Test
    void terminerNeModifiePasLaMissionDOrigine() {
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN));

        mission.terminer();

        assertFalse(mission.estTerminee());
    }

    @Test
    void terminerUneMissionDejaTermineeEstRefuse() {
        // Given
        Mission terminee = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN)).terminer();

        // When
        var e = assertThrows(MissionDejaTermineeException.class, terminee::terminer);

        // Then
        assertTrue(e.getMessage().contains("Évacuation"));
    }
}
