package com.supdevinci.rebelalliancemissionplanner.config;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public MissionService missionService(MissionRepository missionRepository,
                                         VaisseauRepository vaisseauRepository,
                                         PlaneteRepository planeteRepository,
                                         PersonnageRepository personnageRepository) {
        return new MissionService(missionRepository, vaisseauRepository, planeteRepository, personnageRepository);
    }

    @Bean
    public CatalogueService catalogueService(VaisseauRepository vaisseauRepository,
                                             PlaneteRepository planeteRepository,
                                             PersonnageRepository personnageRepository) {
        return new CatalogueService(vaisseauRepository, planeteRepository, personnageRepository);
    }
}
