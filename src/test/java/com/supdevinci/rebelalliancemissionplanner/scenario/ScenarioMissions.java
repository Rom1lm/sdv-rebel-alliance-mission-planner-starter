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

        Mission reconnaissance = service.creerMission("Reconnaissance", YAVIN_IV, X_WING, List.of(LUKE));
        assertThat(reconnaissance.planete().nom()).isEqualTo("Yavin IV");
        assertThat(reconnaissance.vaisseau().nom()).isEqualTo("X-wing");
        assertThat(reconnaissance.personnages()).extracting(Personnage::nom)
                .containsExactly("Luke Skywalker");

        Mission evacuation = service.creerMission("Évacuation", HOTH, MILLENNIUM_FALCON, List.of(HAN, CHEWBACCA));
        assertThat(evacuation.personnages()).extracting(Personnage::nom)
                .containsExactly("Han Solo", "Chewbacca");

        assertThatThrownBy(() -> service.creerMission("Perdue", PLANETE_INCONNUE, REBEL_TRANSPORT, List.of(LEIA)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessage("Planète introuvable dans le catalogue : id 999");

        assertThatThrownBy(() -> service.creerMission("À l'étroit", HOTH, X_WING, List.of(BIGGS, LEIA)))
                .isInstanceOf(EquipageTropNombreuxException.class)
                .hasMessageContaining("X-wing")
                .hasMessageContaining("2 personnes, maximum 1");

        assertThatThrownBy(() -> service.creerMission("Renfort", HOTH, X_WING, List.of(BIGGS)))
                .isInstanceOf(VaisseauDejaEnMissionException.class)
                .hasMessage("Le vaisseau X-wing est déjà engagé sur la mission Reconnaissance");

        assertThatThrownBy(() -> service.creerMission(" ", HOTH, REBEL_TRANSPORT, List.of(LEIA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom de la mission")
                .hasMessageContaining("est obligatoire");

        assertThatThrownBy(() -> service.creerMission("Vaisseau vide", HOTH, REBEL_TRANSPORT, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La mission Vaisseau vide doit avoir au moins un membre d'équipage");

        assertThat(service.trouverMission(reconnaissance.id())).isEqualTo(reconnaissance);

        UUID idInconnu = UUID.randomUUID();
        assertThatThrownBy(() -> service.trouverMission(idInconnu))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining(idInconnu.toString());

        // À la fin, seules les deux missions acceptées sont planifiées
        assertThat(service.listerMissions()).containsExactlyInAnyOrder(reconnaissance, evacuation);
    }
}
