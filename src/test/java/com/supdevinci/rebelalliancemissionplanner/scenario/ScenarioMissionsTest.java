package com.supdevinci.rebelalliancemissionplanner.scenario;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

class ScenarioMissionsTest extends ScenarioMissions {

    private final MissionService service = new MissionService(
            new MissionRepositoryInMemory(),
            new VaisseauRepositoryInMemory(),
            new PlaneteRepositoryInMemory(),
            new PersonnageRepositoryInMemory());

    @Override
    protected MissionService service() {
        return service;
    }
}
