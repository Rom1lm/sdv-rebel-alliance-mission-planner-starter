package com.supdevinci.rebelalliancemissionplanner.service;


import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MissionService {

    private final MissionRepository missionRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;
    private final int maxMissionsEnCours;
    private static final Logger LOG = LoggerFactory.getLogger(MissionService.class);


    public MissionService(MissionRepository missionRepository,
                          VaisseauRepository vaisseauRepository,
                          PlaneteRepository planeteRepository,
                          PersonnageRepository personnageRepository,
                          @Value("${mission.max-missions-en-cours}") int maxMissionsEnCours) {

        this.missionRepository = missionRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.planeteRepository = planeteRepository;
        this.personnageRepository = personnageRepository;
        this.maxMissionsEnCours = maxMissionsEnCours;
    }

    public Mission creerMission(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {

        LOG.debug("Demande de création : {} (planète {}, vaisseau {}, équipage {})", nom, planeteId, vaisseauId, equipageIds);

        // R1 : la planète, le vaisseau et chaque membre de l'équipage doivent exister
        Planete planete = planeteRepository.findById(planeteId)
                .orElseThrow(() -> new ElementIntrouvableException("Planète", planeteId));

        Vaisseau vaisseau = vaisseauRepository.findById(vaisseauId)
                .orElseThrow(() -> new ElementIntrouvableException("Vaisseau", vaisseauId));

        List<Personnage> equipage = new ArrayList<>();
        for (int personnageId : equipageIds) {
            Personnage personnage = personnageRepository.findById(personnageId)
                    .orElseThrow(() -> new ElementIntrouvableException("Personnage", personnageId));
            equipage.add(personnage);
        }

        // R2 : l'équipage ne peut pas dépasser 1 pilote + la capacité passagers
        int max = vaisseau.capacitePassagers() + 1;
        if (equipage.size() > max) {
            throw new EquipageTropNombreuxException(vaisseau.nom(), equipage.size(), max);
        }

        List<Mission> missionsEnCours = missionRepository.findAll().stream()
                .filter(mission -> !mission.estTerminee())
                .toList();

        // R6 : le nombre de missions en cours est limité.
        // Vérifiée avant R3 : avec 4 vaisseaux, R3 refuserait toujours la 5e mission avant R6.
        if (missionsEnCours.size() >= maxMissionsEnCours) {
            throw new TropDeMissionsException(maxMissionsEnCours);
        }

        // R3 (modifiée par R5) : un vaisseau ne peut pas être engagé sur deux missions non terminées
        missionsEnCours.stream()
                .filter(mission -> mission.vaisseau().id() == vaisseauId)
                .findFirst()
                .ifPresent(mission -> {
                    throw new VaisseauDejaEnMissionException(vaisseau.nom(), mission.nom());
                });

        // Règles respectées : on crée la mission et on l'enregistre
        UUID id = UUID.randomUUID();
        Mission mission = new Mission(id, nom, planete, vaisseau, equipage);
        Mission enregistree = missionRepository.save(mission);
        LOG.info("Mission créée : {} (id {}, vaisseau {})", nom, id, vaisseau.nom());
        return enregistree;
    }

    // R5 : terminer une mission libère son vaisseau
    public Mission terminerMission(UUID id) {
        Mission terminee = missionRepository.save(trouverMission(id).terminer());
        LOG.info("Mission terminée : {} (id {}), vaisseau {} libéré",
                terminee.nom(), id, terminee.vaisseau().nom());
        return terminee;
    }

    public Mission trouverMission(UUID id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Mission", id));
    }

    public List<Mission> listerMissions() {
        return missionRepository.findAll();
    }

    public int getMaxMissionsEnCours() {
        return maxMissionsEnCours;
    }
}
