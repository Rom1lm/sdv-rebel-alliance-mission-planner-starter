package com.supdevinci.rebelalliancemissionplanner.scenario;

import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

// Le même scénario, mais c'est Spring qui crée les objets et les relie (voir ServiceConfig).
// @DirtiesContext : les missions créées ici ne doivent pas rester dans le contexte partagé avec d'autres tests.
@SpringBootTest
@DirtiesContext
class ScenarioMissionsSpringTest extends ScenarioMissions {

    @Autowired
    private MissionService service;

    @Override
    protected MissionService service() {
        return service;
    }
}
