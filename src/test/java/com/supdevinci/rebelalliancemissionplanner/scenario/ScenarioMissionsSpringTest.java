package com.supdevinci.rebelalliancemissionplanner.scenario;

import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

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
