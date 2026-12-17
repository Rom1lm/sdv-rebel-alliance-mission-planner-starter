package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

import java.util.List;

public record PlanetesDTO(List<PlaneteDTO> planetes, int total) {

    public static PlanetesDTO from(List<Planete> planetes) {
        List<PlaneteDTO> dtos = planetes.stream().map(PlaneteDTO::from).toList();
        return new PlanetesDTO(dtos, dtos.size());
    }
}
