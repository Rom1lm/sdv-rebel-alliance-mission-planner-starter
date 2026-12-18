package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test unitaire
public class MissionRepositoryFichierTest {
    @TempDir
    Path dossier;
    private final JsonMapper mapper = JsonMapper.builder().build();
    private static final Mission RECONNAISSANCE = new Mission(UUID.randomUUID(), "Reconnaissance",
            new Planete(3, "Yavin IV"), new Vaisseau(12, "X-wing", 0),
            List.of(new Personnage(1, "Luke Skywalker")));
    private MissionRepositoryFichier depot(Path fichier) {
        return new MissionRepositoryFichier(fichier, mapper);
    }
    @Test
    void unFichierAbsentDonneUneListeVide() {
        // Given
        Path fichier = dossier.resolve("missions.json");
        // When / Then
        assertTrue(depot(fichier).findAll().isEmpty());
    }
    @Test
    void enregistrerPuisRelireApresRedemarrageDonneLaMemeMission() {
        // Given
        Path fichier = dossier.resolve("missions.json");
        depot(fichier).save(RECONNAISSANCE);
        // When
        List<Mission> relues = depot(fichier).findAll();
        // Then
        assertEquals(List.of(RECONNAISSANCE), relues);
    }
    @Test
    void enregistrerDeuxMissionsGardeLesDeux() {
        Path fichier = dossier.resolve("missions.json");
        MissionRepositoryFichier depot = depot(fichier);
        Mission autre = new Mission(UUID.randomUUID(), "Évacuation",
                new Planete(4, "Hoth"), new Vaisseau(10, "Millennium Falcon", 6),
                List.of(new Personnage(14, "Han Solo")));
        depot.save(RECONNAISSANCE);
        depot.save(autre);
        assertEquals(2, depot(fichier).findAll().size());
    }
    @Test
    void enregistrerUneMissionTermineeRemplaceLAncienneVersion() {
        // Given
        Path fichier = dossier.resolve("missions.json");
        MissionRepositoryFichier depot = depot(fichier);
        depot.save(RECONNAISSANCE);
        // When
        depot.save(RECONNAISSANCE.terminer());
        // Then
        List<Mission> missions = depot(fichier).findAll();
        assertEquals(1, missions.size());
        assertTrue(missions.get(0).estTerminee());
    }
    @Test
    void retrouverUneMissionParSonId() {
        Path fichier = dossier.resolve("missions.json");
        depot(fichier).save(RECONNAISSANCE);
        assertEquals(RECONNAISSANCE, depot(fichier).findById(RECONNAISSANCE.id()).orElseThrow());
    }
    @Test
    void leDossierAbsentEstCreeALaPremiereEcriture() {
        // Given
        Path fichier = dossier.resolve("data").resolve("missions.json");
        // When
        depot(fichier).save(RECONNAISSANCE);
        // Then
        assertTrue(Files.exists(fichier));
    }


}
