package com.supdevinci.rebelalliancemissionplanner.service;


import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import java.util.List;

public class MissionService {

    private final MissionRepository missionRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;

    public MissionService(MissionRepository missionRepository,
                          VaisseauRepository vaisseauRepository,
                          PlaneteRepository planeteRepository,
                          PersonnageRepository personnageRepository) {
        this.missionRepository = missionRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.planeteRepository = planeteRepository;
        this.personnageRepository = personnageRepository;
    }

    public Mission creerMission(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
        // R1 : la planète, le vaisseau et chaque membre de l'équipage doivent exister
        planeteRepository.findById(planeteId)
                .orElseThrow(() -> new ElementIntrouvableException(
                        "Planète " + planeteId + " introuvable dans le catalogue"));

        Vaisseau vaisseau = vaisseauRepository.findById(vaisseauId)
                .orElseThrow(() -> new ElementIntrouvableException(
                        "Vaisseau " + vaisseauId + " introuvable dans le catalogue"));

        for (int personnageId : equipageIds) {
            personnageRepository.findById(personnageId)
                    .orElseThrow(() -> new ElementIntrouvableException(
                            "Personnage " + personnageId + " introuvable dans le catalogue"));
        }

        //R2 : L'équipage ne peut pas dépasser la capacité du vaisseau : un pilote + ses passagers.

        int capacite = vaisseau.capacitePassagers();
        int max = capacite + 1;

        if (equipageIds.size() > max) {
            throw new EquipageTropNombreuxException(
                    "Le vaisseau " + vaisseau.nom() + " accepte " + max
                            + " personnes au plus (1 pilote + " + capacite + " passagers), équipage demandé : "
                            + equipageIds.size());
        }

        //R3 : Un vaisseau ne peut pas être engagé sur deux missions à la fois.

        boolean  dejaEnMission = missionRepository.findAll().stream()
                .anyMatch(mission -> mission.vaisseauId() == vaisseauId);
        ;




    }




}
