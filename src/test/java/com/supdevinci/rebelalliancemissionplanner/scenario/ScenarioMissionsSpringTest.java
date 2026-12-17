package com.supdevinci.rebelalliancemissionplanner.scenario;

import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

<<<<<<< HEAD
=======
// Le même scénario, mais c'est Spring qui crée les objets et les relie (voir ServiceConfig).
// @DirtiesContext : les missions créées ici ne doivent pas rester dans le contexte partagé avec d'autres tests.
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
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
