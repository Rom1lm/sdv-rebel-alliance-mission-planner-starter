package com.supdevinci.rebelalliancemissionplanner.service;


import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import java.util.ArrayList;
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
                .orElseThrow(() -> new ElementIntrouvableException("Planète", planeteId));

        Planete planete = planeteRepository.findById(planeteId)
                .orElseThrow(() -> new ElementIntrouvableException("Planète", planeteId));

        List<Personnage> equipage = new ArrayList<>();
        for (int personnageId : equipageIds) {
            Personnage personnage = personnageRepository.findById(personnageId)
                    .orElseThrow(() -> new ElementIntrouvableException("Personnage", personnageId));
            equipage.add(personnage);
        }

        Vaisseau vaisseau = vaisseauRepository.findById(vaisseauId)
                .orElseThrow(() -> new ElementIntrouvableException("Vaisseau", vaisseauId));

        for (int personnageId : equipageIds) {
            personnageRepository.findById(personnageId)
                    .orElseThrow(() -> new ElementIntrouvableException("Personnage", personnageId));
        }


        //R2 : L'équipage ne peut pas dépasser la capacité du vaisseau : un pilote + ses passagers.

        int capacite = vaisseau.capacitePassagers();
        int max = capacite + 1;

        if (equipageIds.size() > max) {
            throw new EquipageTropNombreuxException(vaisseau.nom(), equipageIds.size(), max);
        }


        //R3 : Un vaisseau ne peut pas être engagé sur deux missions à la fois.

        boolean  dejaEnMission = missionRepository
                .findAll()
                .stream()
                .anyMatch(mission -> mission.vaisseau().id() == vaisseauId);
        ;

        if (!dejaEnMission){
            throw new VaisseauDejaEnMissionException(vaisseau.nom(), vaisseauId);
        }

        // Toutes les règles sont respectées : on crée la mission et on l'enregistre
        int id = missionRepository.findAll().size() + 1;
        Mission mission = new Mission(id, nom, planete, vaisseau, equipage);
        missionRepository.save(mission);
        return mission;
    }

    public Mission trouverMission(int id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Mission", id));
    }

    public List<Mission> listerMissions() {
        return missionRepository.findAll();
    }
}
