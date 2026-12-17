package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, PlaneteDTO planete, VaisseauDTO vaisseau, List<PersonnageDTO> equipage,
                         String statut) {
    public static MissionDTO from(Mission mission) {
        return new MissionDTO(
                mission.id(),
                mission.nom(),
                PlaneteDTO.from(mission.planete()),
                VaisseauDTO.from(mission.vaisseau()),
                mission.personnages().stream().map(PersonnageDTO::from).toList(),
                mission.statut().name());
    }
}
