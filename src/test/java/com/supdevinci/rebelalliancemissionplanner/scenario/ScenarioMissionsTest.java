package com.supdevinci.rebelalliancemissionplanner.scenario;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

<<<<<<< HEAD
=======
// Le scénario sans Spring : on crée et on relie les objets à la main.
>>>>>>> f7e80ed384f1f2f296d1b3eef90f0189204ff481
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
