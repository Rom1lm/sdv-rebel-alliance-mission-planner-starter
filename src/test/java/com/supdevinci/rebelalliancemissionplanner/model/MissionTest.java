package com.supdevinci.rebelalliancemissionplanner.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

<<<<<<< HEAD
=======
// Une mission invalide ne doit pas pouvoir être construite, même sans passer par le service.
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
class MissionTest {

    private static final UUID ID = UUID.randomUUID();
    private static final Planete HOTH = new Planete(4, "Hoth");
    private static final Vaisseau FALCON = new Vaisseau(10, "Millennium Falcon", 6);
    private static final Personnage HAN = new Personnage(14, "Han Solo");
    private static final Personnage CHEWBACCA = new Personnage(13, "Chewbacca");

    @Test
    void une_mission_complete_est_construite() {
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, List.of(HAN, CHEWBACCA));

        assertThat(mission.nom()).isEqualTo("Évacuation");
        assertThat(mission.personnages()).containsExactly(HAN, CHEWBACCA);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void un_nom_vide_est_refuse(String nom) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(ID, nom, HOTH, FALCON, List.of(HAN)))
                .withMessageContaining("nom");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void un_equipage_vide_est_refuse(List<Personnage> equipage) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(ID, "Évacuation", HOTH, FALCON, equipage))
                .withMessageContaining("au moins un membre d'équipage");
    }

    @Test
    void un_membre_d_equipage_null_est_refuse() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(ID, "Évacuation", HOTH, FALCON, Arrays.asList(HAN, null)))
                .withMessageContaining("membre vide");
    }

    @Test
    void un_identifiant_absent_est_refuse() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(null, "Évacuation", HOTH, FALCON, List.of(HAN)))
                .withMessageContaining("identifiant");
    }

    @Test
    void une_planete_absente_est_refusee() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(ID, "Évacuation", null, FALCON, List.of(HAN)))
                .withMessageContaining("planète");
    }

    @Test
    void un_vaisseau_absent_est_refuse() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Mission(ID, "Évacuation", HOTH, null, List.of(HAN)))
                .withMessageContaining("vaisseau");
    }

    @Test
    void vider_la_liste_d_origine_ne_rend_pas_la_mission_invalide() {
        List<Personnage> equipage = new ArrayList<>(List.of(HAN, CHEWBACCA));
        Mission mission = new Mission(ID, "Évacuation", HOTH, FALCON, equipage);

        equipage.clear();

        assertThat(mission.personnages()).containsExactly(HAN, CHEWBACCA);
    }
}
