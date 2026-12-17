package com.supdevinci.rebelalliancemissionplanner.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.junit.jupiter.api.Test;

<<<<<<< HEAD
=======
// L'histoire est écrite une seule fois ; chaque sous-classe choisit qui crée le service :
// nous (ScenarioMissionsTest) ou Spring (ScenarioMissionsSpringTest).
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
abstract class ScenarioMissions {

    private static final int YAVIN_IV = 3;
    private static final int HOTH = 4;
    private static final int PLANETE_INCONNUE = 999;

    private static final int MILLENNIUM_FALCON = 10;
    private static final int X_WING = 12;
    private static final int REBEL_TRANSPORT = 17;

    private static final int LUKE = 1;
    private static final int LEIA = 5;
    private static final int BIGGS = 9;
    private static final int CHEWBACCA = 13;
    private static final int HAN = 14;

    protected abstract MissionService service();

    @Test
    void l_alliance_planifie_ses_missions() {
        MissionService service = service();

        // Au départ, aucune mission n'est planifiée
        assertThat(service.listerMissions()).isEmpty();

<<<<<<< HEAD
=======
        // Luke part seul vers Yavin IV, en X-wing
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        Mission reconnaissance = service.creerMission("Reconnaissance", YAVIN_IV, X_WING, List.of(LUKE));
        assertThat(reconnaissance.planete().nom()).isEqualTo("Yavin IV");
        assertThat(reconnaissance.vaisseau().nom()).isEqualTo("X-wing");
        assertThat(reconnaissance.personnages()).extracting(Personnage::nom)
                .containsExactly("Luke Skywalker");

<<<<<<< HEAD
=======
        // Han et Chewbacca partent vers Hoth, à bord du Millennium Falcon
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        Mission evacuation = service.creerMission("Évacuation", HOTH, MILLENNIUM_FALCON, List.of(HAN, CHEWBACCA));
        assertThat(evacuation.personnages()).extracting(Personnage::nom)
                .containsExactly("Han Solo", "Chewbacca");

<<<<<<< HEAD
=======
        // Leia vise une planète absente du catalogue : refusé
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        assertThatThrownBy(() -> service.creerMission("Perdue", PLANETE_INCONNUE, REBEL_TRANSPORT, List.of(LEIA)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessage("Planète introuvable dans le catalogue : id 999");

<<<<<<< HEAD
=======
        // Biggs et Leia veulent monter à deux dans un X-wing : refusé, il n'y a qu'une place
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        assertThatThrownBy(() -> service.creerMission("À l'étroit", HOTH, X_WING, List.of(BIGGS, LEIA)))
                .isInstanceOf(EquipageTropNombreuxException.class)
                .hasMessageContaining("X-wing")
                .hasMessageContaining("2 personnes, maximum 1");

<<<<<<< HEAD
=======
        // Biggs veut le X-wing, mais Luke l'utilise déjà : refusé
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        assertThatThrownBy(() -> service.creerMission("Renfort", HOTH, X_WING, List.of(BIGGS)))
                .isInstanceOf(VaisseauDejaEnMissionException.class)
                .hasMessage("Le vaisseau X-wing est déjà engagé sur la mission Reconnaissance");

<<<<<<< HEAD
=======
        // Une mission sans nom : refusé
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        assertThatThrownBy(() -> service.creerMission(" ", HOTH, REBEL_TRANSPORT, List.of(LEIA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom de la mission")
                .hasMessageContaining("est obligatoire");

<<<<<<< HEAD
=======
        // Une mission sans équipage : refusé
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        assertThatThrownBy(() -> service.creerMission("Vaisseau vide", HOTH, REBEL_TRANSPORT, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La mission Vaisseau vide doit avoir au moins un membre d'équipage");

<<<<<<< HEAD
        assertThat(service.trouverMission(reconnaissance.id())).isEqualTo(reconnaissance);

=======
        // On retrouve la mission de Luke grâce à son identifiant
        assertThat(service.trouverMission(reconnaissance.id())).isEqualTo(reconnaissance);

        // Un identifiant inconnu ne mène à aucune mission
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
        UUID idInconnu = UUID.randomUUID();
        assertThatThrownBy(() -> service.trouverMission(idInconnu))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining(idInconnu.toString());

        // À la fin, seules les deux missions acceptées sont planifiées
        assertThat(service.listerMissions()).containsExactlyInAnyOrder(reconnaissance, evacuation);
    }
}
