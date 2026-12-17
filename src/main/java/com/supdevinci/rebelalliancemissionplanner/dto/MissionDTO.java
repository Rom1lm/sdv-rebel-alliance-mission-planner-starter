package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, ReferenceDTO planete, ReferenceDTO vaisseau, List<ReferenceDTO> equipage) {

    public static MissionDTO from(Mission mission) {
        return new MissionDTO(
                mission.id(),
                mission.nom(),
                new ReferenceDTO(mission.planete().id(), mission.planete().nom()),
                new ReferenceDTO(mission.vaisseau().id(), mission.vaisseau().nom()),
                mission.personnages().stream()
                        .map(p -> new ReferenceDTO(p.id(), p.nom()))
                        .toList());
    }
}
